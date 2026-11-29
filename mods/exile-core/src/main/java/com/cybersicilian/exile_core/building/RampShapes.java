package com.cybersicilian.exile_core.building;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The shapes of one ramp piece. A ramp is {@link RampBlock#LENGTH} pieces that climb one block between them, so piece
 * {@code p} (1 at the foot, {@code LENGTH} against the step) runs from {@code (p - 1) / LENGTH} to {@code p / LENGTH}
 * of a block high.
 *
 * <p>Minecraft collides with boxes only, so each piece's slope is a staircase of risers one sixteenth of a block high:
 * anything that can step up a sixteenth (every mob, mount and player, and any vehicle entity with a step height) rides
 * up without a jolt. Each riser sits half a tread early, so the stepped surface stays within a thirty-second of the
 * drawn slope. The outline uses half as many risers, and the occlusion shape (face culling, light) stays wholly under
 * the drawn slope, so a ramp beside a wall never hides a sliver of the wall it doesn't cover.
 */
public final class RampShapes {
    private RampShapes() {}

    private static final int SIXTEENTHS = 16;

    private static final VoxelShape[][] COLLISION = build(1, 0.5, 1);
    private static final VoxelShape[][] OUTLINE = build(2, 0.5, 1);
    /** Riser i starts at t = i / steps at the height the slope has there, so it never pokes above the slope. */
    private static final VoxelShape[][] OCCLUSION = build(1, 0, 0);

    /** The fine stepped shape entities collide with. {@code uphill} is the direction the ramp climbs toward. */
    public static VoxelShape collision(int piece, Direction uphill) {
        return COLLISION[piece - 1][uphill.get2DDataValue()];
    }

    /** The coarser shape for the outline and clicks. */
    public static VoxelShape outline(int piece, Direction uphill) {
        return OUTLINE[piece - 1][uphill.get2DDataValue()];
    }

    /** The shape that hides neighbours' faces and blocks light: never more than the drawn wedge. */
    public static VoxelShape occlusion(int piece, Direction uphill) {
        return OCCLUSION[piece - 1][uphill.get2DDataValue()];
    }

    /** Height of piece {@code piece}'s downhill edge, in sixteenths of a block. */
    public static int low(int piece) {
        return (piece - 1) * SIXTEENTHS / RampBlock.LENGTH;
    }

    /** Height of the drawn slope across piece {@code piece} at {@code t} (0 downhill, 1 uphill), in blocks. */
    public static double surface(int piece, double t) {
        return (low(piece) + rise() * t) / SIXTEENTHS;
    }

    private static int rise() {
        return SIXTEENTHS / RampBlock.LENGTH;
    }

    private static VoxelShape[][] build(int sixteenthsPerRiser, double start, int reach) {
        VoxelShape[][] all = new VoxelShape[RampBlock.LENGTH][4];
        for (int piece = 1; piece <= RampBlock.LENGTH; piece++) {
            for (Direction uphill : Direction.Plane.HORIZONTAL) {
                all[piece - 1][uphill.get2DDataValue()] = stepped(piece, uphill, sixteenthsPerRiser, start, reach);
            }
        }
        return all;
    }

    /**
     * Base slab at the downhill height, then one box per riser running from where the riser starts to the uphill
     * edge. Riser {@code i} of {@code steps} starts at {@code t = (i + start) / steps} and tops out at the slope's
     * height at {@code t = (i + reach) / steps}.
     */
    private static VoxelShape stepped(int piece, Direction uphill, int sixteenthsPerRiser, double start, int reach) {
        int steps = Math.max(1, rise() / sixteenthsPerRiser);
        int low = low(piece);
        VoxelShape shape = low > 0 ? box(uphill, 0, 1, 0, low / (double) SIXTEENTHS) : Shapes.empty();
        for (int i = 0; i < steps; i++) {
            double from = (i + start) / steps;
            double top = surface(piece, (i + reach) / (double) steps);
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
