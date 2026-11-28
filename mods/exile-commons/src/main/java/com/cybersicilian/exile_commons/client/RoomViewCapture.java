package com.cybersicilian.exile_commons.client;

import com.cybersicilian.exile_commons.ExileCommons;
import com.cybersicilian.exile_commons.room.RoomViews;
import com.cybersicilian.exile_commons.world.RoomViewNetwork;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Takes the room pictures the server asks for: up to {@link RoomViews#MAX_VIEWS} frames of what this player sees,
 * a second and a half apart, downscaled to {@link RoomViews#WIDTH}x{@link RoomViews#HEIGHT}. Automatic and unseen
 * (Ian, 28 Nov 2026): the frame is read from the game's own render target right after the world is drawn and before
 * the hand, HUD, chat and screens, so nothing flickers and nothing outside the game window is ever read. Only while
 * the player is inside the room. Pictures go to the server's judge and are never written to disk. The pack README
 * says that room judging may use in-game views.
 */
public final class RoomViewCapture {
    private static final int TICKS_BETWEEN = 30;

    private static int id;
    private static AABB room;
    private static int taken;
    private static int wait;
    private static boolean armed;

    private RoomViewCapture() {
    }

    public static void request(RoomViewNetwork.Request r) {
        Minecraft mc = Minecraft.getInstance();
        if (room != null) {
            finish(); // one request at a time; the old one gets what it has
        }
        AABB box = new AABB(r.min().getX(), r.min().getY(), r.min().getZ(),
                r.max().getX() + 1, r.max().getY() + 1, r.max().getZ() + 1);
        if (mc.player == null || !box.contains(mc.player.position())) {
            PacketDistributor.sendToServer(new RoomViewNetwork.Done(r.id()));
            return;
        }
        id = r.id();
        room = box;
        taken = 0;
        wait = 0;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (room == null || armed) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !room.contains(mc.player.position())) {
            finish();
            return;
        }
        if (wait > 0) {
            wait--;
            return;
        }
        armed = true; // the next frame's world pass is captured
    }

    @SubscribeEvent
    public static void onWorldDrawn(RenderLevelStageEvent event) {
        // AFTER_LEVEL: the world is in the main target; the hand, HUD, chat and any screen are not drawn yet.
        if (!armed || event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        armed = false;
        Minecraft mc = Minecraft.getInstance();
        try (NativeImage shot = Screenshot.takeScreenshot(mc.getMainRenderTarget());
             NativeImage small = new NativeImage(RoomViews.WIDTH, RoomViews.HEIGHT, false)) {
            shot.resizeSubRectTo(0, 0, shot.getWidth(), shot.getHeight(), small);
            byte[] png = small.asByteArray();
            if (RoomViews.acceptable(png)) {
                List<byte[]> parts = RoomViews.split(png);
                for (int i = 0; i < parts.size(); i++) {
                    PacketDistributor.sendToServer(new RoomViewNetwork.Part(id, taken, i, parts.size(), parts.get(i)));
                }
                taken++;
            }
        } catch (IOException | RuntimeException e) {
            ExileCommons.LOG.warn("Room picture failed", e);
            finish();
            return;
        }
        if (taken >= RoomViews.MAX_VIEWS) {
            finish();
        } else {
            wait = TICKS_BETWEEN;
        }
    }

    private static void finish() {
        if (room != null) {
            PacketDistributor.sendToServer(new RoomViewNetwork.Done(id));
        }
        armed = false;
        room = null;
    }
}
