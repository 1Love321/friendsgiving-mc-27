package com.cybersicilian.exile_command.client;

import com.cybersicilian.exile_command.ExileCommand;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * The tactical camera: while the view is open the camera stays at the player's eyes by the post but looks where
 * the view says (any yaw, pitch from straight down to straight up) and zooms its field of view like a spyglass. It
 * keeps the frame's matrices so the screen can turn the cursor into a world ray and units into screen points.
 * Every hook returns at once when the view is closed, so first person is untouched for anyone not at a post.
 */
@EventBusSubscriber(modid = ExileCommand.MODID, value = Dist.CLIENT)
public final class TacticalView {
    static final float MAX_PITCH = 89F;
    static final double MAX_ZOOM = 8;

    static boolean active;
    static float yaw, pitch;
    static double zoom = 1;

    private static final Matrix4f VIEW_PROJ = new Matrix4f();
    private static Vec3 camera = Vec3.ZERO;
    private static boolean captured;

    private TacticalView() {
    }

    static void begin(float startYaw, float startPitch) {
        active = true;
        UnitBook.clear();
        yaw = startYaw;
        pitch = Mth.clamp(startPitch, -MAX_PITCH, MAX_PITCH);
        zoom = 1;
        captured = false;
    }

    static void end() {
        active = false;
        UnitBook.clear();
    }

    /** Turns the view to face {@code target}. */
    static void lookAt(Vec3 target) {
        Vec3 from = camera();
        double dx = target.x - from.x, dy = target.y - from.y, dz = target.z - from.z;
        yaw = Mth.wrapDegrees(Draw.bearing(from, target));
        pitch = Mth.clamp((float) (-Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG), -MAX_PITCH, MAX_PITCH);
    }

    /** Where the camera is: the player's eyes (the view never moves it). */
    static Vec3 camera() {
        if (captured) return camera;
        var p = net.minecraft.client.Minecraft.getInstance().player;
        return p == null ? Vec3.ZERO : p.getEyePosition();
    }

    static void turn(float dYaw, float dPitch) {
        yaw = Mth.wrapDegrees(yaw + dYaw);
        pitch = Mth.clamp(pitch + dPitch, -MAX_PITCH, MAX_PITCH);
    }

    static void zoom(double factor) {
        zoom = Mth.clamp(zoom * factor, 1, MAX_ZOOM);
    }

    /** Ray through screen point (x, y) of a {@code w} by {@code h} screen: {origin, unit direction}, or null. */
    @Nullable
    static Vec3[] ray(double x, double y, int w, int h) {
        if (!captured) return null;
        Matrix4f inv = new Matrix4f(VIEW_PROJ).invert();
        float nx = (float) (2 * x / w - 1), ny = (float) (1 - 2 * y / h);
        Vector4f near = inv.transform(new Vector4f(nx, ny, -1, 1));
        Vector4f far = inv.transform(new Vector4f(nx, ny, 1, 1));
        near.div(near.w);
        far.div(far.w);
        Vec3 origin = camera.add(near.x, near.y, near.z);
        Vec3 dir = new Vec3(far.x - near.x, far.y - near.y, far.z - near.z).normalize();
        return new Vec3[] {origin, dir};
    }

    /** Where world point {@code p} falls on a {@code w} by {@code h} screen, or null behind the camera. */
    @Nullable
    static double[] project(Vec3 p, int w, int h) {
        if (!captured) return null;
        Vector4f c = VIEW_PROJ.transform(new Vector4f((float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z), 1));
        if (c.w <= 0.05F) return null;
        return new double[] {(c.x / c.w + 1) / 2 * w, (1 - c.y / c.w) / 2 * h};
    }

    @SubscribeEvent
    static void onAngles(ViewportEvent.ComputeCameraAngles e) {
        if (!active) return;
        e.setYaw(yaw);
        e.setPitch(pitch);
        e.setRoll(0);
    }

    @SubscribeEvent
    static void onFov(ViewportEvent.ComputeFov e) {
        if (active) e.setFOV(e.getFOV() / zoom);
    }

    @SubscribeEvent
    static void onStage(RenderLevelStageEvent e) {
        if (!active || e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        VIEW_PROJ.set(e.getProjectionMatrix()).mul(e.getModelViewMatrix());
        camera = e.getCamera().getPosition();
        captured = true;
    }

    @SubscribeEvent
    static void onHand(RenderHandEvent e) {
        if (active) e.setCanceled(true);
    }

    @SubscribeEvent
    static void onHud(RenderGuiEvent.Pre e) {
        if (active) e.setCanceled(true);
    }

    @SubscribeEvent
    static void onHighlight(RenderHighlightEvent.Block e) {
        if (active) e.setCanceled(true);
    }
}
