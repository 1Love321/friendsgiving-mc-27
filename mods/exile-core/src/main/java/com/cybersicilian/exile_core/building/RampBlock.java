package com.cybersicilian.exile_core.building;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

/**
 * An Eco-style ramp: a wedge that mounts, carts and walkers ride up instead of jumping (see {@link RampShapes}).
 * {@code facing} is the way it climbs, taken from where the placer looks, so you face the step you are ramping onto.
 *
 * <p>Slopes pick themselves, with no extra clicks. A ramp placed against a step is steep (one block up in one).
 * Placing a second ramp just below a steep one, facing the same way, turns the pair into a gentle ramp (low then high
 * piece, one block up in two); break the low piece and the high one goes back to steep. A ramp placed against a bottom
 * slab is a low piece, climbing half a block. Sneak to place a plain steep ramp.
 */
public class RampBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<RampBlock> CODEC = simpleCodec(RampBlock::new);
    public static final EnumProperty<RampSlope> SLOPE = EnumProperty.create("slope", RampSlope.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public RampBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SLOPE, RampSlope.STEEP)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SLOPE, WATERLOGGED);
    }

    // --- shapes ---

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RampShapes.outline(state.getValue(SLOPE), state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RampShapes.collision(state.getValue(SLOPE), state.getValue(FACING));
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return RampShapes.occlusion(state.getValue(SLOPE), state.getValue(FACING));
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.WATER && state.getFluidState().isSource();
    }

    // --- placement: the slope picks itself ---

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction uphill = context.getHorizontalDirection();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        RampSlope slope = context.isSecondaryUseActive() ? RampSlope.STEEP : slopeAgainst(level, pos.relative(uphill), uphill);
        return defaultBlockState().setValue(FACING, uphill).setValue(SLOPE, slope)
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    /** What a new ramp climbing {@code uphill} should be, given the block it climbs onto. */
    private static RampSlope slopeAgainst(BlockGetter level, BlockPos above, Direction uphill) {
        BlockState next = level.getBlockState(above);
        if (isRamp(next, uphill, RampSlope.STEEP)) return RampSlope.LOW;
        if (next.getBlock() instanceof RampBlock) return RampSlope.STEEP;
        VoxelShape shape = next.getCollisionShape(level, above);
        if (shape.isEmpty()) return RampSlope.STEEP;
        double top = shape.max(Direction.Axis.Y);
        return top > 0.4 && top < 0.6 ? RampSlope.LOW : RampSlope.STEEP;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (state.getValue(SLOPE) != RampSlope.LOW) return;
        BlockPos above = pos.relative(state.getValue(FACING));
        BlockState next = level.getBlockState(above);
        if (isRamp(next, state.getValue(FACING), RampSlope.STEEP)) {
            level.setBlock(above, next.setValue(SLOPE, RampSlope.HIGH), Block.UPDATE_ALL);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
            BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        Direction uphill = state.getValue(FACING);
        if (state.getValue(SLOPE) == RampSlope.HIGH && direction == uphill.getOpposite()
                && !isRamp(neighbor, uphill, RampSlope.LOW)) {
            return state.setValue(SLOPE, RampSlope.STEEP);
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    private static boolean isRamp(BlockState state, Direction uphill, RampSlope slope) {
        return state.getBlock() instanceof RampBlock && state.getValue(FACING) == uphill && state.getValue(SLOPE) == slope;
    }

    // --- water (facing rotates and mirrors in HorizontalDirectionalBlock) ---

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
