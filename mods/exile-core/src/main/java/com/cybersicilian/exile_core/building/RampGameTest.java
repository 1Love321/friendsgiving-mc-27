package com.cybersicilian.exile_core.building;

import com.cybersicilian.exile_core.ExileCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Ramps are smooth for anything with a small step height: a "cart" that can step only a fifth of a block (a pig with
 * its step height cut) drives up a steep ramp and a gentle pair onto a block, and stalls at the same block bare.
 * Also: a ramp placed below a steep one makes a gentle pair, and breaking the low piece makes the high one steep.
 */
@GameTestHolder(ExileCore.MODID)
@PrefixGameTestTemplate(false)
public final class RampGameTest {
    private RampGameTest() {}

    /** Smaller than any whole step, larger than a ramp's riser. */
    private static final double CART_STEP = 0.2;

    @GameTest(template = "ramp_lanes", timeoutTicks = 40)
    public static void lowStepVehiclesClimbRamps(GameTestHelper helper) {
        RampBlock ramp = RampRegistry.RAMPS.get("cobblestone").get();
        // Three lanes along z, climbing north onto a block at z = 0: steep ramp, gentle pair, nothing.
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 5; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 1, 0), Blocks.STONE);
        }
        helper.setBlock(new BlockPos(0, 1, 1), rampState(ramp, RampSlope.STEEP));
        helper.setBlock(new BlockPos(1, 1, 1), rampState(ramp, RampSlope.HIGH));
        helper.setBlock(new BlockPos(1, 1, 2), rampState(ramp, RampSlope.LOW));

        String[] lanes = {"steep ramp", "gentle ramp", "bare step"};
        double[] heights = new double[3];
        for (int lane = 0; lane < 3; lane++) heights[lane] = drive(helper, lane) - helper.absolutePos(BlockPos.ZERO).getY();
        // Standing on the block at z = 0 is y = 2 in test coordinates; on the floor is y = 1.
        if (Math.abs(heights[0] - 2) > 0.01 || Math.abs(heights[1] - 2) > 0.01) {
            helper.fail("A step-" + CART_STEP + " cart should top both ramps; ended at y " + heights[0] + " (" + lanes[0]
                    + ") and " + heights[1] + " (" + lanes[1] + ")");
            return;
        }
        if (heights[2] > 1.01) {
            helper.fail("The bare step should stop a step-" + CART_STEP + " cart; it reached y " + heights[2]);
            return;
        }
        helper.succeed();
    }

    /** Drives a low-step pig north from z = 4.5 for four blocks and returns where its feet end up. */
    private static double drive(GameTestHelper helper, int lane) {
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(lane + 0.5, 1, 4.5));
        pig.setNoAi(true);
        pig.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(CART_STEP);
        pig.setBaby(true);   // narrower than one lane, so the lanes don't touch
        for (int i = 0; i < 50; i++) pig.move(MoverType.SELF, new Vec3(0, -0.2, -0.08));
        double y = pig.getY();
        pig.discard();
        return y;
    }

    @GameTest(template = "empty")
    public static void gentlePairFormsAndUnforms(GameTestHelper helper) {
        RampBlock ramp = RampRegistry.RAMPS.get("oak").get();
        BlockPos high = new BlockPos(1, 1, 1);
        BlockPos low = high.relative(Direction.SOUTH);
        helper.setBlock(high, rampState(ramp, RampSlope.STEEP));
        BlockState lowState = rampState(ramp, RampSlope.LOW);
        helper.setBlock(low, lowState);
        ramp.setPlacedBy(helper.getLevel(), helper.absolutePos(low), lowState, null, ItemStack.EMPTY);
        if (helper.getBlockState(high).getValue(RampBlock.SLOPE) != RampSlope.HIGH) {
            helper.fail("A ramp placed below a steep one should make it the high piece, got " + helper.getBlockState(high));
            return;
        }
        helper.setBlock(low, Blocks.AIR);
        if (helper.getBlockState(high).getValue(RampBlock.SLOPE) != RampSlope.STEEP) {
            helper.fail("Breaking the low piece should make the high one steep again, got " + helper.getBlockState(high));
            return;
        }
        helper.succeed();
    }

    private static BlockState rampState(RampBlock ramp, RampSlope slope) {
        return ramp.defaultBlockState().setValue(RampBlock.FACING, Direction.NORTH).setValue(RampBlock.SLOPE, slope);
    }
}
