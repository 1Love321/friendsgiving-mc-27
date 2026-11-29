package com.cybersicilian.exile_core.building;

import com.cybersicilian.exile_core.ExileCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Ramps are smooth for anything with a small step height, and one placement lays the whole ramp. In the
 * {@code ramp_lanes} template (3 wide, 6 deep) every ramp climbs north onto a block at z = 0, so its pieces run from
 * z = 1 (the top) to z = {@link RampBlock#LENGTH} (the foot).
 */
@GameTestHolder(ExileCore.MODID)
@PrefixGameTestTemplate(false)
public final class RampGameTest {
    private RampGameTest() {}

    /** Smaller than any whole step, larger than a ramp's riser. */
    private static final double CART_STEP = 0.2;

    @GameTest(template = "ramp_lanes", timeoutTicks = 40)
    public static void lowStepVehiclesClimbRamps(GameTestHelper helper) {
        floorAndStep(helper);
        RampBlock ramp = RampRegistry.RAMPS.get("cobblestone").get();
        for (int piece = RampBlock.LENGTH; piece >= 1; piece--) {
            helper.setBlock(new BlockPos(0, 1, footToTop(piece)), piece(ramp, piece));
        }
        double up = drive(helper, 0), bare = drive(helper, 2);
        // On the block at z = 0 is y = 2 in test coordinates; on the floor is y = 1.
        if (Math.abs(up - 2) > 0.01) {
            helper.fail("A step-" + CART_STEP + " cart should top the ramp; it ended at y " + up);
            return;
        }
        if (bare > 1.01) {
            helper.fail("The bare step should stop a step-" + CART_STEP + " cart; it reached y " + bare);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "ramp_lanes")
    public static void onePlacementLaysTheRampAndOneBreakTakesIt(GameTestHelper helper) {
        floorAndStep(helper);
        RampBlock ramp = RampRegistry.RAMPS.get("oak").get();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(180);   // looking north, at the step

        // Blocked: something in the way of the third piece, so nothing is placed.
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.STONE);
        place(helper, player, ramp, 2);
        if (helper.getBlockState(new BlockPos(2, 1, 1)).is(ramp)) {
            helper.fail("A ramp was placed with a block where its third piece goes");
            return;
        }

        place(helper, player, ramp, 0);
        for (int piece = 1; piece <= RampBlock.LENGTH; piece++) {
            BlockState got = helper.getBlockState(new BlockPos(0, 1, footToTop(piece)));
            if (!got.is(ramp) || got.getValue(RampBlock.PIECE) != piece || got.getValue(RampBlock.FACING) != Direction.NORTH) {
                helper.fail("Piece " + piece + " should be a north-facing ramp piece, got " + got);
                return;
            }
        }

        // Break a middle piece as a survival player: the ramp goes, and drops one ramp.
        BlockPos middle = helper.absolutePos(new BlockPos(0, 1, footToTop(2)));
        BlockState state = helper.getLevel().getBlockState(middle);
        ramp.playerWillDestroy(helper.getLevel(), middle, state, player);
        helper.getLevel().removeBlock(middle, false);
        for (int z = 1; z <= RampBlock.LENGTH; z++) {
            if (helper.getBlockState(new BlockPos(0, 1, z)).is(ramp)) {
                helper.fail("Breaking piece 2 left a piece at z = " + z);
                return;
            }
        }
        int dropped = countDropped(helper, ramp);
        if (dropped != 1) {
            helper.fail("Breaking the ramp should drop one ramp, dropped " + dropped);
            return;
        }

        // A creative player breaking the foot gets nothing.
        helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2)).forEach(ItemEntity::discard);
        place(helper, player, ramp, 1);
        Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        BlockPos foot = helper.absolutePos(new BlockPos(1, 1, footToTop(1)));
        ramp.playerWillDestroy(helper.getLevel(), foot, helper.getLevel().getBlockState(foot), creative);
        helper.getLevel().removeBlock(foot, false);
        if (helper.getBlockState(new BlockPos(1, 1, 1)).is(ramp) || countDropped(helper, ramp) != 0) {
            helper.fail("A creative break should take the whole ramp and drop nothing, dropped " + countDropped(helper, ramp));
            return;
        }
        helper.succeed();
    }

    private static int countDropped(GameTestHelper helper, RampBlock ramp) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2)).stream()
                .filter(e -> e.getItem().is(ramp.asItem()) && e.isAlive()).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** A stone floor at y = 0 and a stone step at y = 1, z = 0, across all three lanes. */
    private static void floorAndStep(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 6; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 1, 0), Blocks.STONE);
        }
    }

    /** Where piece {@code piece} of a north-climbing ramp onto z = 0 sits. */
    private static int footToTop(int piece) {
        return RampBlock.LENGTH + 1 - piece;
    }

    private static BlockState piece(RampBlock ramp, int piece) {
        return ramp.defaultBlockState().setValue(RampBlock.FACING, Direction.NORTH).setValue(RampBlock.PIECE, piece);
    }

    /** Uses a ramp on the floor just in front of the step in lane {@code x}, as {@code player}. */
    private static void place(GameTestHelper helper, Player player, RampBlock ramp, int x) {
        BlockPos floor = helper.absolutePos(new BlockPos(x, 0, 1));
        ItemStack stack = new ItemStack(ramp);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    /** Drives a low-step pig north from z = 5.5 for five blocks and returns where its feet end up. */
    private static double drive(GameTestHelper helper, int lane) {
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(lane + 0.5, 1, 5.5));
        pig.setNoAi(true);
        pig.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(CART_STEP);
        pig.setBaby(true);   // narrower than one lane, so the lanes don't touch
        for (int i = 0; i < 50; i++) pig.move(MoverType.SELF, new Vec3(0, -0.2, -0.1));
        double y = pig.getY() - helper.absolutePos(BlockPos.ZERO).getY();
        pig.discard();
        return y;
    }
}
