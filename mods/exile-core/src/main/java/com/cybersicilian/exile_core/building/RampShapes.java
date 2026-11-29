package com.cybersicilian.exile_core.building;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A ramp's shapes. Minecraft collides with boxes only, so the slope is a staircase of risers one sixteenth of a block
 * high: anything that can step up a sixteenth (every mob, mount and player, and any vehicle entity with a step height)
 * rides up it without a jolt, where a bare block needs a full jump. Each riser sits half a tread early, so the stepped
 * surface stays within a thirty-second of the drawn slope.
 *
 * <p>The outline and selection shape uses four steps, so the highlight reads as a wedge instead of sixteen lines. The
 * occlusion shape (face culling, light) stays wholly under the drawn slope, so a ramp beside a wall never hides a
 * sliver of the wall it doesn't cover.
 */
public final class RampShapes {
    private RampShapes() {}

    private static final int COLLISION_STEPS_PER_BLOCK = 16;
    private static final int OUTLINE_STEPS_PER_BLOCK = 4;

    private static final Map<RampSlope, Map<Direction, VoxelShape>> COLLISION = build(COLLISION_STEPS_PER_BLOCK, 0.5, 1);
    private static final Map<RampSlope, Map<Direction, VoxelShape>> OUTLINE = build(OUTLINE_STEPS_PER_BLOCK, 0.5, 1);
    /** Riser i starts at t = i / steps at the height the slope has there, so it never pokes above the slope. */
    private static final Map<RampSlope, Map<Direction, VoxelShape>> OCCLUSION = build(COLLISION_STEPS_PER_BLOCK, 0, 0);

    /** The fine stepped shape entities collide with. {@code uphill} is the direction the ramp climbs toward. */
    public static VoxelShape collision(RampSlope slope, Direction uphill) {
        return COLLISION.get(slope).get(uphill);
    }

    /** The coarse shape for the outline and clicks. */
    public static VoxelShape outline(RampSlope slope, Direction uphill) {
        return OUTLINE.get(slope).get(uphill);
    }

    /** The shape that hides neighbours' faces and blocks light: never more than the drawn wedge. */
    public static VoxelShape occlusion(RampSlope slope, Direction uphill) {
        return OCCLUSION.get(slope).get(uphill);
    }

    /** Height of the drawn slope at {@code t} (0 at the downhill edge, 1 at the uphill edge), in blocks. */
    public static double surface(RampSlope slope, double t) {
        return (slope.low + slope.rise() * t) / 16.0;
    }

    private static Map<RampSlope, Map<Direction, VoxelShape>> build(int stepsPerBlock, double start, int reach) {
        Map<RampSlope, Map<Direction, VoxelShape>> all = new EnumMap<>(RampSlope.class);
        for (RampSlope slope : RampSlope.values()) {
            Map<Direction, VoxelShape> byFacing = new EnumMap<>(Direction.class);
            for (Direction uphill : Direction.Plane.HORIZONTAL) byFacing.put(uphill, stepped(slope, uphill, stepsPerBlock, start, reach));
            all.put(slope, byFacing);
        }
        return all;
    }

    /**
     * Base slab at the downhill height, then one box per riser running from where the riser starts to the uphill
     * edge. {@code steps} risers split the rise evenly; riser {@code i} starts at {@code t = (i + start) / steps} and
     * tops out at the slope's height at {@code t = (i + reach) / steps}.
     */
    private static VoxelShape stepped(RampSlope slope, Direction uphill, int stepsPerBlock, double start, int reach) {
        int steps = Math.max(1, slope.rise() * stepsPerBlock / 16);
        VoxelShape shape = slope.low > 0 ? box(uphill, 0, 1, 0, slope.low / 16.0) : Shapes.empty();
        for (int i = 0; i < steps; i++) {
            double from = (i + start) / steps;
            double top = surface(slope, (i + reach) / (double) steps);
            if (from < 1 && top > 0) shape = Shapes.or(shape, box(uphill, from, 1, 0, top));
        }
        return shape.optimize();
    }

    /** A full-width box spanning {@code t0..t1} along the climb and {@code y0..y1} up, turned to face {@code uphill}. */
    private static VoxelShape box(Direction uphill, double t0, double t1, double y0, double y1) {
        return switch (uphill) {
            // t runs from the downhill edge toward the uphill one.
            case NORTH -> Shapes.box(0, y0, 1 - t1, 1, y1, 1 - t0);
            case SOUTH -> Shapes.box(0, y0, t0, 1, y1, t1);
            case WEST -> Shapes.box(1 - t1, y0, 0, 1 - t0, y1, 1);
            case EAST -> Shapes.box(t0, y0, 0, t1, y1, 1);
            default -> throw new IllegalArgumentException("A ramp faces a horizontal direction, not " + uphill);
        };
    }
}
