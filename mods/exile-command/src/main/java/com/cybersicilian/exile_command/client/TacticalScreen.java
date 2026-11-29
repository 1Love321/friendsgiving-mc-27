package com.cybersicilian.exile_command.client;

import com.cybersicilian.exile_command.logic.ScreenRect;
import com.cybersicilian.exile_command.net.CommandNetwork;
import com.cybersicilian.exile_command.order.OrderKind;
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
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The tactical view at a command post. A screen, so it owns the mouse and keys while open and claims no key
 * binding. Left drag selects (shift adds), double click selects all of a kind in sight, right click orders a move
 * (ground) or an attack (a hostile), right drag turns, A/D or Q/E turn, W/S tilt, scroll zooms, H holds, R
 * releases, Escape leaves. Only units the post can see are drawn or selectable.
 */
public final class TacticalScreen extends Screen {
    private static final int SELECTED = 0xFF55FF55, MOVE_MARK = 0xFF7FD4FF, ATTACK_MARK = 0xFFFF5555;
    private static final double CLICK_SLOP = 4, TURN_PER_PIXEL = 0.3;
    private static final long DOUBLE_CLICK_MS = 300;

    private final BlockPos post;
    private final int range;
    private final List<PathfinderMob> inSight = new ArrayList<>();
    private final Set<Integer> selected = new LinkedHashSet<>();
    private boolean fromServer;
    private int ticks;
    private long lastFrame = Util.getMillis();
    @Nullable private double[] dragStart;
    private double rightTravel;
    private long lastClickAt;
    @Nullable private Entity lastClicked;
    @Nullable private Vec3 mark;
    private int markColor;
    private long markAt;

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
        // Closing the screen gives the mouse back to first person; the view's hooks go quiet with it.
        if (!fromServer && Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(CommandNetwork.LeaveView.INSTANCE);
        }
    }

    @Override
    public void tick() {
        if (ticks++ % 5 == 0) refresh();
    }

    private void refresh() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        inSight.clear();
        inSight.addAll(mc.level.getEntitiesOfClass(PathfinderMob.class, new AABB(post).inflate(range),
                e -> Sight.commandable(e, mc.player) && Sight.sees(mc.level, post, range, e)));
        selected.removeIf(id -> inSight.stream().noneMatch(e -> e.getId() == id));
    }

    // --- drawing ---

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        turnByKeys(mouseX);
        for (PathfinderMob e : inSight) {
            Vec3 at = e.getPosition(partialTick);
            if (selected.contains(e.getId())) ring(g, at.add(0, 0.05, 0), e.getBbWidth() * 0.75, SELECTED);
            healthBar(g, e, at.add(0, e.getBbHeight() + 0.4, 0));
        }
        if (mark != null) {
            long age = Util.getMillis() - markAt;
            if (age < 1000) ring(g, mark, 0.4 + age / 1000.0 * 0.6, markColor);
            else mark = null;
        }
        if (dragStart != null) {
            ScreenRect r = ScreenRect.of(dragStart[0], dragStart[1], mouseX, mouseY);
            if (!r.isClick(CLICK_SLOP)) {
                g.fill((int) r.minX(), (int) r.minY(), (int) r.maxX(), (int) r.maxY(), 0x3355FF55);
                g.renderOutline((int) r.minX(), (int) r.minY(), (int) (r.maxX() - r.minX()), (int) (r.maxY() - r.minY()), SELECTED);
            }
        }
        g.drawString(font, Component.translatable("screen.exile_command.selected", selected.size(), inSight.size()), 6, 6, 0xFFFFFFFF);
        g.drawCenteredString(font, Component.translatable("screen.exile_command.help"), width / 2, height - 14, 0xFFDDDDDD);
    }

    private void turnByKeys(int mouseX) {
        long now = Util.getMillis();
        float dt = Math.min((now - lastFrame) / 1000F, 0.1F);
        lastFrame = now;
        long w = Minecraft.getInstance().getWindow().getWindow();
        float yaw = 0, pitch = 0;
        if (down(w, GLFW.GLFW_KEY_A) || down(w, GLFW.GLFW_KEY_Q) || mouseX <= 1) yaw -= 90;
        if (down(w, GLFW.GLFW_KEY_D) || down(w, GLFW.GLFW_KEY_E) || mouseX >= width - 2) yaw += 90;
        if (down(w, GLFW.GLFW_KEY_W)) pitch -= 60;
        if (down(w, GLFW.GLFW_KEY_S)) pitch += 60;
        if (yaw != 0 || pitch != 0) TacticalView.turn(yaw * dt / (float) TacticalView.zoom, pitch * dt / (float) TacticalView.zoom);
    }

    private static boolean down(long window, int key) {
        return InputConstants.isKeyDown(window, key);
    }

    private void ring(GuiGraphics g, Vec3 center, double radius, int color) {
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            double[] p = TacticalView.project(center.add(Math.cos(a) * radius, 0, Math.sin(a) * radius), width, height);
            if (p != null) g.fill((int) p[0] - 1, (int) p[1] - 1, (int) p[0] + 1, (int) p[1] + 1, color);
        }
    }

    private void healthBar(GuiGraphics g, LivingEntity e, Vec3 head) {
        double[] p = TacticalView.project(head, width, height);
        if (p == null) return;
        int x = (int) p[0] - 8, y = (int) p[1];
        float f = Math.max(0, Math.min(1, e.getHealth() / e.getMaxHealth()));
        int color = f > 0.5F ? 0xFF55DD55 : f > 0.25F ? 0xFFDDDD55 : 0xFFDD5555;
        g.fill(x - 1, y - 1, x + 17, y + 2, 0xAA000000);
        g.fill(x, y, x + Math.round(16 * f), y + 1, color);
    }

    // --- input ---

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) dragStart = new double[] {x, y};
        if (button == 1) rightTravel = 0;
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button == 1) {
            rightTravel += Math.abs(dx) + Math.abs(dy);
            TacticalView.turn((float) (dx * TURN_PER_PIXEL / TacticalView.zoom), (float) (dy * TURN_PER_PIXEL / TacticalView.zoom));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 0 && dragStart != null) {
            select(ScreenRect.of(dragStart[0], dragStart[1], x, y), x, y);
            dragStart = null;
        } else if (button == 1 && rightTravel < CLICK_SLOP) {
            order(x, y);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        TacticalView.zoom(scrollY > 0 ? 1.25 : 0.8);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_H) send(OrderKind.HOLD, BlockPos.ZERO, -1);
        else if (key == GLFW.GLFW_KEY_R) send(OrderKind.RELEASE, BlockPos.ZERO, -1);
        else return super.keyPressed(key, scan, modifiers);
        return true;
    }

    private void select(ScreenRect r, double x, double y) {
        boolean add = hasShiftDown();
        if (!add) selected.clear();
        if (!r.isClick(CLICK_SLOP)) {
            for (PathfinderMob e : inSight) {
                double[] p = TacticalView.project(e.position().add(0, e.getBbHeight() / 2, 0), width, height);
                if (p != null && r.contains(p[0], p[1])) selected.add(e.getId());
            }
            return;
        }
        Entity hit = entityAt(x, y, new ArrayList<>(inSight));
        long now = Util.getMillis();
        if (hit != null && lastClicked != null && hit.getType() == lastClicked.getType() && now - lastClickAt < DOUBLE_CLICK_MS) {
            for (PathfinderMob e : inSight) {
                double[] p = TacticalView.project(e.position(), width, height);
                if (e.getType() == hit.getType() && p != null && p[0] >= 0 && p[0] <= width && p[1] >= 0 && p[1] <= height) {
                    selected.add(e.getId());
                }
            }
        } else if (hit != null && !selected.remove(hit.getId())) {
            selected.add(hit.getId());
        }
        lastClicked = hit;
        lastClickAt = now;
    }

    private void order(double x, double y) {
        Minecraft mc = Minecraft.getInstance();
        Vec3[] ray = TacticalView.ray(x, y, width, height);
        if (selected.isEmpty() || ray == null || mc.level == null) return;
        Vec3 end = ray[0].add(ray[1].scale(range + 16));
        List<Entity> foes = new ArrayList<>(mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(post).inflate(range),
                e -> e instanceof Enemy && e.isAlive()));
        Entity foe = entityAt(x, y, foes);
        BlockHitResult ground = Sight.hit(mc.level, ray[0], end, true);
        if (foe != null && (ground == null || foe.distanceToSqr(ray[0]) < ground.getLocation().distanceToSqr(ray[0]))) {
            send(OrderKind.ATTACK, foe.blockPosition(), foe.getId());
            mark(foe.position(), ATTACK_MARK);
        } else if (ground != null) {
            BlockPos at = ground.getDirection() == Direction.UP ? ground.getBlockPos().above()
                    : ground.getBlockPos().relative(ground.getDirection());
            send(OrderKind.MOVE, at, -1);
            mark(Vec3.atBottomCenterOf(at).add(0, 0.05, 0), MOVE_MARK);
        }
    }

    private void mark(Vec3 at, int color) {
        mark = at;
        markColor = color;
        markAt = Util.getMillis();
    }

    private void send(OrderKind kind, BlockPos target, int entity) {
        if (!selected.isEmpty()) PacketDistributor.sendToServer(new CommandNetwork.Command(List.copyOf(selected), kind, target, entity));
    }

    /** The nearest of {@code candidates} under screen point (x, y). */
    @Nullable
    private Entity entityAt(double x, double y, List<? extends Entity> candidates) {
        Vec3[] ray = TacticalView.ray(x, y, width, height);
        if (ray == null) return null;
        Vec3 end = ray[0].add(ray[1].scale(range + 16));
        Entity best = null;
        double bestD = Double.MAX_VALUE;
        for (Entity e : candidates) {
            var hit = e.getBoundingBox().inflate(0.25).clip(ray[0], end);
            if (hit.isPresent() && hit.get().distanceToSqr(ray[0]) < bestD) {
                bestD = hit.get().distanceToSqr(ray[0]);
                best = e;
            }
        }
        return best;
    }
}
