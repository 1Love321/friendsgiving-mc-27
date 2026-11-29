package com.cybersicilian.exile_core.storage.client;

import com.cybersicilian.exile_core.hud.client.Bezel;
import com.cybersicilian.exile_core.storage.InventoryLock;
import com.cybersicilian.exile_core.storage.StockpileRegistry;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client side of storage: stick posts (ropes, floor, tally slate), piles, and the flaps over locked inventory rows.
 * A locked row is pack space you don't have yet (rows come with the backpack you wear, #16), so it is drawn as one
 * strapped-down leather flap with a brass buckle (one flap for rows next to each other), not nine locks.
 */
public final class StorageClient {
    private static final int LEATHER = 0xFF5A3A22, LEATHER_HI = 0xFF6E4A2C, STITCH = 0xFFC8A878;

    private StorageClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(StockpileRegistry.STICK_POST_BE.get(), PostRenderer::new);
            e.registerBlockEntityRenderer(StockpileRegistry.PILE_BE.get(), PileRenderer::new);
        });
        NeoForge.EVENT_BUS.addListener(StorageClient::drawLocks);
    }

    private static void drawLocks(ContainerScreenEvent.Render.Foreground e) {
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
        int top = Integer.MIN_VALUE, bottom = 0, left = 0, right = 0;
        for (Map.Entry<Integer, int[]> row : rows.entrySet()) {   // rows next to each other share one flap
            int y = row.getKey();
            if (top != Integer.MIN_VALUE && y != bottom + 1) {
                flap(e.getGuiGraphics(), left, top, right, bottom);
                top = Integer.MIN_VALUE;
            }
            if (top == Integer.MIN_VALUE) {
                top = y - 1;
                left = row.getValue()[0] - 1;
                right = row.getValue()[1] + 17;
            }
            bottom = y + 17;
        }
        if (top != Integer.MIN_VALUE) flap(e.getGuiGraphics(), left, top, right, bottom);
    }

    /** A leather flap over x0..x1, y0..y1: stitched round its edge, a strap down the middle and a brass buckle. */
    static void flap(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);   // over the items' z, so nothing shows through
        g.fill(x0, y0, x1, y1, Bezel.OUTLINE);
        g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, LEATHER);
        g.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, LEATHER_HI);
        for (int x = x0 + 3; x < x1 - 3; x += 3) {   // running stitch, top and bottom
            g.fill(x, y0 + 3, x + 2, y0 + 4, STITCH);
            g.fill(x, y1 - 4, x + 2, y1 - 3, STITCH);
        }
        int mx = (x0 + x1) / 2;
        g.fill(mx - 3, y0, mx + 3, y1, Bezel.OUTLINE);   // the strap
        g.fill(mx - 2, y0, mx + 2, y1, LEATHER_HI);
        int my = (y0 + y1) / 2;
        g.fill(mx - 4, my - 4, mx + 4, my + 4, Bezel.BRASS_DARK);   // the buckle, the same size on any flap
        g.fill(mx - 3, my - 3, mx + 3, my + 3, Bezel.OUTLINE);
        g.fill(mx - 4, my - 4, mx + 4, my - 3, Bezel.BRASS_HI);
        g.fill(mx - 1, my - 3, mx + 1, my + 3, Bezel.BRASS);   // its tongue
        g.pose().popPose();
    }
}
