package com.cybersicilian.exile_core.storage.client;

import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.storage.InventoryLock;
import com.cybersicilian.exile_core.storage.StockpileRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client side of storage: stick posts (ropes, floor, tally slate), piles, and the locked inventory rows. In play your
 * own rows stop at one and the backpack you wear carries the rest (#16), so locked rows aren't drawn as slots at all:
 * they are a plain patch of the panel's parchment with an engraved edge and the backpack's mark, and hovering it says
 * where the rest of your things go. Rows next to each other are one patch.
 */
public final class StorageClient {
    /** The kit's parchment and engraving (tools/gui/kit_textures.py: PANEL, GRAIN, ENGRAVE, LIP). */
    private static final int PANEL = 0xFFB9A47C, GRAIN = 0xFFAC966E, ENGRAVE = 0xFF4A3826, LIP = 0xFFA38C64;
    private static final ResourceLocation BACKPACK = ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "inventory/backpack");
    /** Where this frame's patches are, in screen pixels, for the hover text. */
    private static final List<int[]> PATCHES = new ArrayList<>();

    private StorageClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(StockpileRegistry.STICK_POST_BE.get(), PostRenderer::new);
            e.registerBlockEntityRenderer(StockpileRegistry.PILE_BE.get(), PileRenderer::new);
        });
        NeoForge.EVENT_BUS.addListener(StorageClient::drawLocks);
        NeoForge.EVENT_BUS.addListener(StorageClient::hover);
    }

    private static void drawLocks(ContainerScreenEvent.Render.Foreground e) {
        PATCHES.clear();
        Player player = Minecraft.getInstance().player;
        if (!InventoryLock.active(player)) return;
        Map<Integer, int[]> rows = new TreeMap<>();   // slot y -> {left x, right x}
        for (Slot slot : e.getContainerScreen().getMenu().slots) {
            if (!slot.isActive() || !(slot.container instanceof Inventory)) continue;
            if (!InventoryLock.isLocked(player, slot.getContainerSlot())) continue;
            int[] span = rows.computeIfAbsent(slot.y, y -> new int[] {slot.x, slot.x});
            span[0] = Math.min(span[0], slot.x);
            span[1] = Math.max(span[1], slot.x);
        }
        AbstractContainerScreen<?> screen = e.getContainerScreen();
        int top = Integer.MIN_VALUE, bottom = 0, left = 0, right = 0;
        for (Map.Entry<Integer, int[]> row : rows.entrySet()) {   // rows next to each other share one patch
            int y = row.getKey();
            if (top != Integer.MIN_VALUE && y != bottom + 1) {
                patch(e.getGuiGraphics(), screen, left, top, right, bottom);
                top = Integer.MIN_VALUE;
            }
            if (top == Integer.MIN_VALUE) {
                top = y - 1;
                left = row.getValue()[0] - 1;
                right = row.getValue()[1] + 17;
            }
            bottom = y + 17;
        }
        if (top != Integer.MIN_VALUE) patch(e.getGuiGraphics(), screen, left, top, right, bottom);
    }

    /** The parchment grain at texture pixel x, y: the same function the kit textures use, so a patch is seamless. */
    static boolean grain(int x, int y) {
        return ((x * 31 + y * 17) ^ (x * y)) % 11 == 0;
    }

    /** Parchment over x0..x1, y0..y1 (texture pixels, the screen's own origin), an engraved edge, the backpack mark. */
    static void patch(GuiGraphics g, AbstractContainerScreen<?> screen, int x0, int y0, int x1, int y1) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);   // over the items' z, so nothing shows through
        g.fill(x0, y0, x1, y1, PANEL);
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) if (grain(x, y)) g.fill(x, y, x + 1, y + 1, GRAIN);
        }
        engrave(g, x0 + 2, y0 + 2, x1 - 3, y1 - 3);
        int mx = (x0 + x1) / 2, my = (y0 + y1) / 2;
        g.blitSprite(BACKPACK, mx - 8, my - 8, 16, 16);
        g.pose().popPose();
        PATCHES.add(new int[] {screen.getGuiLeft() + x0, screen.getGuiTop() + y0, screen.getGuiLeft() + x1, screen.getGuiTop() + y1});
    }

    /** A fine line cut round x0..x1, y0..y1 with its corners left off, its lower-right lip catching the light. */
    static void engrave(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0 + 2, y0 + 1, x1, y0 + 2, LIP);     // lips, one pixel below and right of each cut
        g.fill(x0 + 2, y1 + 1, x1, y1 + 2, LIP);
        g.fill(x0 + 1, y0 + 2, x0 + 2, y1, LIP);
        g.fill(x1 + 1, y0 + 2, x1 + 2, y1, LIP);
        g.fill(x0 + 1, y0, x1, y0 + 1, ENGRAVE);     // the cuts
        g.fill(x0 + 1, y1, x1, y1 + 1, ENGRAVE);
        g.fill(x0, y0 + 1, x0 + 1, y1, ENGRAVE);
        g.fill(x1, y0 + 1, x1 + 1, y1, ENGRAVE);
    }

    private static void hover(ScreenEvent.Render.Post e) {
        if (!(e.getScreen() instanceof AbstractContainerScreen<?> screen) || !screen.getMenu().getCarried().isEmpty()) return;
        for (int[] r : PATCHES) {
            if (e.getMouseX() >= r[0] && e.getMouseX() < r[2] && e.getMouseY() >= r[1] && e.getMouseY() < r[3]) {
                e.getGuiGraphics().renderTooltip(Minecraft.getInstance().font, Component.translatable("exile_core.inventory.pack_rows"),
                        e.getMouseX(), e.getMouseY());
                return;
            }
        }
    }
}
