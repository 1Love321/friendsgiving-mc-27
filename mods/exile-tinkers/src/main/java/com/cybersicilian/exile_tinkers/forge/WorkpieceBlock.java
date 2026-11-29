package com.cybersicilian.exile_tinkers.forge;

import com.cybersicilian.exile.rules.forging.ForgeMove;
import com.cybersicilian.exile_tinkers.act0.Act0;
import com.cybersicilian.exile_tinkers.act0.knapping.HammerWear;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * Metal lying on an anvil, being worked ({@link WorkpieceBlockEntity}). Its face is split into five zones across the
 * smith's view, one per {@link ForgeMove}, left to right: draw, hit, punch, bend, upset. {@link #FACING} points to
 * the smith's right when it was laid down. Use it with a hammer to strike the zone you point at; use it with more of
 * the same ingot to add metal before the first strike; sneak-use to turn the part wheel, or with an empty hand to lift
 * the piece (work and heat stay on it). Breaking it drops the piece.
 */
public class WorkpieceBlock extends BaseEntityBlock {
    public static final MapCodec<WorkpieceBlock> CODEC = simpleCodec(WorkpieceBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Hot enough to glow; set at each interaction (nothing ticks). */
    public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");
    /** Glowing from here up, about where steel turns a dull red. */
    public static final double GLOW_AT = 550.0;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 2, 13);

    public WorkpieceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.EAST)
                .setValue(GLOWING, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, GLOWING);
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
        return new WorkpieceBlockEntity(pos, state);
    }

    /** The move whose zone a hit lands in. */
    public static ForgeMove zone(BlockState state, BlockPos pos, Vec3 hit) {
        Direction right = state.getValue(FACING);
        Vec3 offset = hit.subtract(Vec3.atCenterOf(pos));
        double along = offset.x * right.getStepX() + offset.z * right.getStepZ();
        return ForgeMove.atZone(along + 0.5);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer server) || !(level.getBlockEntity(pos) instanceof WorkpieceBlockEntity piece)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        long now = level.getGameTime();
        if (stack.is(Forge.HAMMERS)) {
            WorkpieceBlockEntity.Strike result = piece.strike(server, zone(state, pos, hit.getLocation()), now);
            if (result != WorkpieceBlockEntity.Strike.NONE) {
                wear(server, hand, stack);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if (piece.add(server, stack, now)) {
            return ItemInteractionResult.SUCCESS;
        }
        server.displayClientMessage(piece.status(now), true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WorkpieceBlockEntity piece) {
            player.displayClientMessage(piece.status(level.getGameTime()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A strike wears the hammer: a Tinkers tool through Tinkers, a hammerstone through knapping's wear. */
    public static void wear(ServerPlayer player, InteractionHand hand, ItemStack hammer) {
        if (player.getAbilities().instabuild) {
            return;
        }
        if (hammer.getItem() instanceof IModifiable && ToolStack.isInitialized(hammer)) {
            ToolDamageUtil.damageAnimated(ToolStack.from(hammer), 1, player, hand);
        } else if (hammer.is(Act0.HAMMERSTONES)) {
            HammerWear.strike(player, hand);
        } else if (hammer.isDamageableItem()) {
            hammer.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WorkpieceBlockEntity piece) {
            ItemStack left = piece.takePiece();
            if (!left.isEmpty()) {
                Block.popResource(level, pos, left);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.getBlockState(pos.below()).isAir();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }
}
