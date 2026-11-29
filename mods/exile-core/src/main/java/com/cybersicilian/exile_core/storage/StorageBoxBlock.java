package com.cybersicilian.exile_core.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Act 0 item storage (design bible: Storage): the woven basket (one row, 9 slots) and the wooden crate (two rows,
 * 18 slots; one per wood). Both hold only items you can't place. They open the plain chest screen for now; the
 * in-world tray the bible asks for comes with the surfaces framework. The hide sack (one row) is picked up with its
 * contents inside: the first container you can move full.
 */
public final class StorageBoxBlock extends BaseEntityBlock {
    public static final MapCodec<StorageBoxBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.intRange(1, 6).fieldOf("rows").forGetter(StorageBoxBlock::rows),
            Codec.BOOL.optionalFieldOf("carried", false).forGetter(StorageBoxBlock::carried),
            propertiesCodec()).apply(i, StorageBoxBlock::new));
    private static final VoxelShape BASKET = box(2, 0, 2, 14, 9, 14);

    private final int rows;
    private final boolean carried;

    public StorageBoxBlock(int rows, Properties props) { this(rows, false, props); }

    /** {@code carried}: picked up with its contents inside (the hide sack) instead of spilling them. */
    public StorageBoxBlock(int rows, boolean carried, Properties props) {
        super(props);
        this.rows = rows;
        this.carried = carried;
    }

    /** Whether breaking it keeps the contents inside the item. */
    public boolean carried() { return carried; }

    /** Rows of nine slots. */
    public int rows() { return rows; }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return rows == 1 ? BASKET : Shapes.block();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new StorageBoxBlockEntity(pos, state); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof StorageBoxBlockEntity box) {
            player.openMenu(box);
            level.playSound(null, pos, rows == 1 ? SoundEvents.BUNDLE_INSERT : SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.6f, 1f);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof StorageBoxBlockEntity box) {
                if (!carried) Containers.dropContents(level, pos, box);
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
}
