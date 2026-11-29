package com.cybersicilian.exile_tinkers.act0.carving;

import com.cybersicilian.exile.rules.knapping.PixelMask;
import com.cybersicilian.exile_core.cue.Cue;
import com.cybersicilian.exile_tinkers.act0.Act0;
import com.cybersicilian.exile_tinkers.forge.WorkpieceBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A stick or bone laid flat to whittle or carve: a 16x16 grid of stock, one cell per pixel of the part it becomes,
 * drawn by {@code client/CarvingRenderer}. {@link #FACING} is the way the carver faced when laying it: the part's
 * sprite lies with its top away from them, so what they cut reads the right way up. Hold use with a knife and sweep
 * to cut ({@link CarvingBlockEntity#cut}); sneak-use an untouched piece to turn to the next part. Breaking an
 * untouched piece gives the stock back.
 */
public class CarvingBlock extends BaseEntityBlock {
    public static final MapCodec<CarvingBlock> CODEC = simpleCodec(CarvingBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** One pixel of bed, one of stock. */
    public static final double HEIGHT = 2.0 / 16.0;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    public CarvingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CarvingBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Act0.CARVING_KNIVES)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && player instanceof ServerPlayer server
                && level.getBlockEntity(pos) instanceof CarvingBlockEntity carving) {
            int[] px = pixel(state.getValue(FACING), pos, hit.getLocation());
            if (carving.cut(server, px[0], px[1])) {
                WorkpieceBlock.wear(server, hand, stack);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer server) {
            Cue.no(server, pos);   // it is cut with a knife in hand
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The sprite pixel (column, row) under a hit on the piece, for a piece laid facing {@code facing}. */
    static int[] pixel(Direction facing, BlockPos pos, Vec3 hit) {
        int n = PixelMask.SIZE;
        int cx = Mth.clamp((int) Math.floor((hit.x - pos.getX()) * n), 0, n - 1);
        int cz = Mth.clamp((int) Math.floor((hit.z - pos.getZ()) * n), 0, n - 1);
        return toSprite(facing, cx, cz);
    }

    /** The block cell (x, z) to the sprite pixel (column, row): row 0 lies away from the carver. */
    public static int[] toSprite(Direction facing, int cx, int cz) {
        int m = PixelMask.SIZE - 1;
        return switch (facing) {
            case SOUTH -> new int[]{m - cx, m - cz};
            case EAST -> new int[]{cz, m - cx};
            case WEST -> new int[]{m - cz, cx};
            default -> new int[]{cx, cz};
        };
    }

    /** The sprite pixel (column, row) to the block cell (x, z): the inverse of {@link #toSprite}. */
    public static int[] toBlock(Direction facing, int x, int y) {
        int m = PixelMask.SIZE - 1;
        return switch (facing) {
            case SOUTH -> new int[]{m - x, m - y};
            case EAST -> new int[]{m - y, x};
            case WEST -> new int[]{y, m - x};
            default -> new int[]{x, y};
        };
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative()
                && level.getBlockEntity(pos) instanceof CarvingBlockEntity carving && carving.untouched()) {
            Block.popResource(level, pos, carving.source());
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }
}
