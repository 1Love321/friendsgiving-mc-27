package com.cybersicilian.exile_commons.client;

import com.cybersicilian.exile_commons.ExileCommons;
import com.cybersicilian.exile_commons.room.RoomViews;
import com.cybersicilian.exile_commons.world.RoomViewNetwork;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Takes the room pictures the server asks for: up to {@link RoomViews#MAX_VIEWS} frames of what this player sees,
 * a second and a half apart, with the HUD and chat hidden, downscaled to {@link RoomViews#WIDTH}x{@link RoomViews#HEIGHT}.
 * Only while the player is inside the room with no screen open; otherwise it declines. A player can turn it off
 * ("shareRoomViews" in the client config); the action bar says when a picture was taken.
 */
public final class RoomViewCapture {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SHARE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SHARE = b.comment("Let the town clerk take a few pictures of a room you stand in, to help judge what kind of room it is.",
                        "They go only to the server's judge and are not kept.")
                .define("shareRoomViews", true);
        SPEC = b.build();
    }

    private static final int TICKS_BETWEEN = 30;

    private static int id;
    private static AABB room;
    private static int taken;
    private static int wait;
    private static boolean armed;
    private static boolean hudWasHidden;

    private RoomViewCapture() {
    }

    public static void request(RoomViewNetwork.Request r) {
        Minecraft mc = Minecraft.getInstance();
        if (room != null) {
            finish(); // one request at a time; the old one gets what it has
        }
        AABB box = new AABB(r.min().getX(), r.min().getY(), r.min().getZ(),
                r.max().getX() + 1, r.max().getY() + 1, r.max().getZ() + 1);
        if (!SHARE.get() || mc.player == null || !box.contains(mc.player.position())) {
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
        if (mc.screen != null) {
            return; // wait until the player closes it
        }
        hudWasHidden = mc.options.hideGui;
        mc.options.hideGui = true; // the next frame renders without HUD or chat
        armed = true;
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Post event) {
        if (!armed) {
            return;
        }
        armed = false;
        Minecraft mc = Minecraft.getInstance();
        mc.options.hideGui = hudWasHidden;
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
                if (mc.player != null) {
                    mc.player.displayClientMessage(Component.translatable("exile_commons.room_views.taken"), true);
                }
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
        if (armed) {
            Minecraft.getInstance().options.hideGui = hudWasHidden;
            armed = false;
        }
        room = null;
    }
}
