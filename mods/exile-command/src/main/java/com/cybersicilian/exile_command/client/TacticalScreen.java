package com.cybersicilian.exile_command.client;

import com.cybersicilian.exile_command.logic.ControlGroups;
import com.cybersicilian.exile_command.logic.ScreenRect;
import com.cybersicilian.exile_command.net.CommandNetwork;
import com.cybersicilian.exile_command.net.UnitState;
import com.cybersicilian.exile_command.order.Sight;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The tactical view at a command post. A screen, so it owns the mouse and keys while open and claims no key
 * binding: {@link TacticalInput} handles them, {@link RosterPanel} is the Tab table. Only units the commander can
 * see from where they stand are drawn or selectable. Q/E or the screen edges turn, W/S tilt, scroll zooms.
 */
public final class TacticalScreen extends Screen {
    private static final int SELECTED = 0xFF55FF55, OTHERS = 0xFFFFA040, PATH = 0xC07FD4FF, ALERT = 0xFFFF4040;

    final BlockPos post;
    final int range;
    final List<PathfinderMob> inSight = new ArrayList<>();
    final Set<Integer> selected = new LinkedHashSet<>();
    final ControlGroups groups = new ControlGroups();
    final TacticalInput input = new TacticalInput(this);
    final RosterPanel roster = new RosterPanel(this);
    private boolean fromServer;
    /** The press went to the roster, so its release isn't a click in the world. */
    private boolean panelPress;
    private int ticks;
    private long lastFrame = Util.getMillis();
    @Nullable private Vec3 mark;
    private int markColor;
    private long markAt;
    @Nullable private Component toast;
    private long toastAt;

    private TacticalScreen(BlockPos post, int range) {
        super(Component.translatable("screen.exile_command.tactical"));
        this.post = post;
        this.range = range;
    }

    public static void open(BlockPos post, int range) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        TacticalView.begin(mc.player.getYRot(), Math.max(mc.player.getXRot(), 30F));
        mc.setScreen(new TacticalScreen(post, range));
    }

    public static void closeFromServer() {
        if (Minecraft.getInstance().screen instanceof TacticalScreen t) {
            t.fromServer = true;
            t.onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // The world is the background: no blur, no dimming.
    }

    @Override
    public void removed() {
        TacticalView.end();
        if (!fromServer && Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(CommandNetwork.LeaveView.INSTANCE);
        }
    }

    @Override
    public void tick() {
        if (ticks++ % 5 == 0) refresh();
    }

    /** Sight from the commander's own eyes, as the server checks it: what is drawn is what can be ordered. */
    private void refresh() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Vec3 eye = Sight.viewpoint(mc.player, post);
        inSight.clear();
        inSight.addAll(mc.level.getEntitiesOfClass(PathfinderMob.class, new AABB(post).inflate(range),
                e -> Sight.commandable(e, mc.player) && Sight.sees(mc.level, eye, range, e)));
        selected.removeIf(id -> inSight.stream().noneMatch(e -> e.getId() == id));
    }

    void mark(Vec3 at, int color) {
        mark = at;
        markColor = color;
        markAt = Util.getMillis();
    }

    void toast(Component message) {
        toast = message;
        toastAt = Util.getMillis();
    }

    // --- drawing ---

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        turnByKeys(mouseX);
        Minecraft mc = Minecraft.getInstance();
        for (PathfinderMob e : inSight) {
            Vec3 at = e.getPosition(partialTick);
            var state = UnitBook.state(e.getId());
            boolean mine = selected.contains(e.getId());
            if (mine || state.flatMap(UnitState::order).isPresent()) drawPath(g, at, state.map(UnitState::path).orElse(List.of()));
            if (mine) Draw.ring(g, width, height, at.add(0, 0.05, 0), e.getBbWidth() * 0.75, SELECTED);
            if (state.flatMap(UnitState::by).filter(by -> mc.player != null && !by.equals(mc.player.getUUID())).isPresent()) {
                Draw.ring(g, width, height, at.add(0, 0.05, 0), e.getBbWidth() * 0.95, OTHERS);
            }
            Draw.healthBar(g, width, height, e, at.add(0, e.getBbHeight() + 0.4, 0));
        }
        drawAlerts(g, mc);
        if (mark != null) {
            long age = Util.getMillis() - markAt;
            if (age < 1000) Draw.ring(g, width, height, mark, 0.4 + age / 1000.0 * 0.6, markColor);
            else mark = null;
        }
        if (input.dragStart != null) {
            ScreenRect r = ScreenRect.of(input.dragStart[0], input.dragStart[1], mouseX, mouseY);
            if (!r.isClick(4)) {
                g.fill((int) r.minX(), (int) r.minY(), (int) r.maxX(), (int) r.maxY(), 0x3355FF55);
                g.renderOutline((int) r.minX(), (int) r.minY(), (int) (r.maxX() - r.minX()), (int) (r.maxY() - r.minY()), SELECTED);
            }
        }
        Draw.compass(g, font, width, TacticalView.yaw);
        g.drawString(font, Component.translatable("screen.exile_command.selected", selected.size(), inSight.size()), 6, 22, 0xFFFFFFFF);
        if (input.armed != null) {
            g.drawCenteredString(font, Component.translatable("screen.exile_command.armed", Component.translatable(input.armed.langKey())),
                    width / 2, height / 2 + 12, 0xFFFFD27F);
        }
        if (toast != null && Util.getMillis() - toastAt < 2000) g.drawCenteredString(font, toast, width / 2, 22, 0xFFFFFFFF);
        roster.render(g, font, mouseX, mouseY);
        if (!roster.contains(mouseX, mouseY)) hover(g, mouseX, mouseY);
        g.drawCenteredString(font, Component.translatable("screen.exile_command.help"), width / 2, height - 24, 0xFFDDDDDD);
        g.drawCenteredString(font, Component.translatable("screen.exile_command.help2"), width / 2, height - 12, 0xFFDDDDDD);
    }

    /** The unit's walk: from where it stands through each waypoint (a patrol runs between its two ends). */
    private void drawPath(GuiGraphics g, Vec3 from, List<BlockPos> path) {
        Vec3 last = from.add(0, 0.1, 0);
        for (BlockPos p : path) {
            Vec3 next = Vec3.atBottomCenterOf(p).add(0, 0.1, 0);
            Draw.path(g, width, height, last, next, PATH);
            last = next;
        }
    }

    /** Units under attack: a pulsing ring when on screen, an arrow at the edge pointing round to them when not. */
    private void drawAlerts(GuiGraphics g, Minecraft mc) {
        if (mc.level == null) return;
        boolean pulse = Util.getMillis() / 250 % 2 == 0;
        for (int id : UnitBook.alerts()) {
            Entity e = mc.level.getEntity(id);
            if (e == null) continue;
            Vec3 mid = e.position().add(0, e.getBbHeight() / 2, 0);
            double[] p = TacticalView.project(mid, width, height);
            if (p != null && p[0] >= 0 && p[0] <= width && p[1] >= 0 && p[1] <= height) {
                if (pulse) Draw.ring(g, width, height, e.position().add(0, 0.05, 0), e.getBbWidth() * 1.2, ALERT);
            } else {
                Draw.edgeArrow(g, width, height, TacticalView.camera(), TacticalView.yaw, mid, ALERT);
            }
        }
    }

    /** Name, role and task of the unit under the cursor. */
    private void hover(GuiGraphics g, int mouseX, int mouseY) {
        if (input.dragStart != null) return;
        Entity e = input.entityAt(mouseX, mouseY, inSight);
        if (e == null) return;
        List<Component> lines = new ArrayList<>();
        lines.add(e.getDisplayName());
        UnitBook.state(e.getId()).ifPresent(s -> {
            lines.add(Component.translatable("screen.exile_command.hover_role", Component.translatable(s.role().langKey()),
                    Component.translatable(s.task().langKey())));
            s.order().ifPresent(o -> lines.add(Component.translatable("screen.exile_command.hover_order", Component.translatable(o.langKey()),
                    Component.translatable("stance.exile_command." + s.stance().id()))));
        });
        g.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private void turnByKeys(int mouseX) {
        long now = Util.getMillis();
        float dt = Math.min((now - lastFrame) / 1000F, 0.1F);
        lastFrame = now;
        long w = Minecraft.getInstance().getWindow().getWindow();
        float yaw = 0, pitch = 0;
        if (down(w, GLFW.GLFW_KEY_Q) || down(w, GLFW.GLFW_KEY_LEFT) || mouseX <= 1) yaw -= 90;
        if (down(w, GLFW.GLFW_KEY_E) || down(w, GLFW.GLFW_KEY_RIGHT) || mouseX >= width - 2) yaw += 90;
        if (down(w, GLFW.GLFW_KEY_W) || down(w, GLFW.GLFW_KEY_UP)) pitch -= 60;
        if (down(w, GLFW.GLFW_KEY_S) || down(w, GLFW.GLFW_KEY_DOWN)) pitch += 60;
        if (yaw != 0 || pitch != 0) TacticalView.turn(yaw * dt / (float) TacticalView.zoom, pitch * dt / (float) TacticalView.zoom);
    }

    private static boolean down(long window, int key) {
        return InputConstants.isKeyDown(window, key);
    }

    // --- input: the panel first, then the world ---

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        panelPress = roster.click(x, y, button);
        if (!panelPress) input.clicked(x, y, button);
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        input.dragged(button, dx, dy);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (!panelPress) input.released(x, y, button);
        panelPress = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!roster.scroll(x, y, scrollY)) TacticalView.zoom(scrollY > 0 ? 1.25 : 0.8);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        return input.key(key) || super.keyPressed(key, scan, modifiers);
    }
}
