package com.cybersicilian.exile_core.building;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

/**
 * An Eco-style ramp: {@link #LENGTH} blocks long, climbing one block, so mounts, carts and walkers ride up a gentle
 * slope instead of jumping (see {@link RampShapes}). {@code facing} is the way it climbs, taken from where the placer
 * looks, so you face the step you are ramping onto.
 *
 * <p>One placement lays the whole ramp, like a bed: the clicked spot is the top piece against the step, and the rest
 * run back toward you. It needs that many replaceable blocks; anyone standing there is lifted onto it. Break any piece
 * and the whole ramp goes, dropping one ramp.
 */
public class RampBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    /** Blocks of run for one block of rise. */
    public static final int LENGTH = 4;
    public static final MapCodec<RampBlock> CODEC = simpleCodec(RampBlock::new);
    /** 1 at the foot of the ramp, {@link #LENGTH} against the step. */
    public static final IntegerProperty PIECE = IntegerProperty.create("piece", 1, LENGTH);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public RampBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PIECE, LENGTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PIECE, WATERLOGGED);
    }

    // --- shapes ---

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RampShapes.outline(state.getValue(PIECE), state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RampShapes.collision(state.getValue(PIECE), state.getValue(FACING));
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return RampShapes.occlusion(state.getValue(PIECE), state.getValue(FACING));
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.WATER && state.getFluidState().isSource();
    }

    // --- placement: one click lays the whole ramp ---

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction uphill = context.getHorizontalDirection();
        Level level = context.getLevel();
        BlockPos top = context.getClickedPos();
        for (int k = 1; k < LENGTH; k++) {
            if (!level.getBlockState(top.relative(uphill, -k)).canBeReplaced(context)) return null;
        }
        return withWater(defaultBlockState().setValue(FACING, uphill).setValue(PIECE, LENGTH), level, top);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;
        Direction uphill = state.getValue(FACING);
        for (int k = 1; k < LENGTH; k++) {
            BlockPos at = pos.relative(uphill, -k);
            level.setBlock(at, withWater(state.setValue(PIECE, LENGTH - k), level, at), Block.UPDATE_ALL);
        }
        liftStandersOnto(level, pos, uphill);
    }

    /** Anyone standing where the ramp went down is set on its surface instead of inside it. */
    private static void liftStandersOnto(Level level, BlockPos top, Direction uphill) {
        for (int k = 0; k < LENGTH; k++) {
            BlockPos at = top.relative(uphill, -k);
            double surface = at.getY() + RampShapes.surface(LENGTH - k, 1);
            for (Entity e : level.getEntities((Entity) null, new AABB(at), e -> !e.isSpectator() && e.getY() < surface)) {
                e.teleportTo(e.getX(), surface, e.getZ());
            }
        }
    }

    private static BlockState withWater(BlockState state, LevelReader level, BlockPos pos) {
        return state.setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    // --- one ramp: a piece without its neighbours goes, and breaking any piece drops the ramp once ---

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
            BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        Direction uphill = state.getValue(FACING);
        int piece = state.getValue(PIECE);
        boolean brokenAbove = direction == uphill && piece < LENGTH && !isPiece(neighbor, uphill, piece + 1);
        boolean brokenBelow = direction == uphill.getOpposite() && piece > 1 && !isPiece(neighbor, uphill, piece - 1);
        if (brokenAbove || brokenBelow) {
            return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    private boolean isPiece(BlockState state, Direction uphill, int piece) {
        return state.is(this) && state.getValue(FACING) == uphill && state.getValue(PIECE) == piece;
    }

    /**
     * Only the top piece's loot drops the ramp. Breaking a lower piece takes the rest down through {@link #updateShape},
     * and the top piece drops as it goes; a creative player, or one without the tool the block needs, takes the top
     * piece first without drops, like a door's other half.
     */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        int piece = state.getValue(PIECE);
        if (!level.isClientSide && piece != LENGTH && (player.isCreative() || !state.canHarvestBlock(level, pos, player))) {
            BlockPos top = pos.relative(state.getValue(FACING), LENGTH - piece);
            BlockState topState = level.getBlockState(top);
            if (isPiece(topState, state.getValue(FACING), LENGTH)) {
                BlockState empty = topState.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlock(top, empty, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    // --- water (facing rotates and mirrors in HorizontalDirectionalBlock) ---

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
