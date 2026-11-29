package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile_core.keep.KeepsState;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A stake's copy of its stockpile for the client: the partner stake and the height. The level's
 * {@link StockpileData} is the record; this only lets the outline be drawn without another packet.
 */
@KeepsState.Exempt("Only a client mirror of the level's stockpile record (StockpileData); the stake itself holds nothing.")
public final class StockpileStakeBlockEntity extends BlockEntity {
    @Nullable private BlockPos partner;
    private int height;

    public StockpileStakeBlockEntity(BlockPos pos, BlockState state) {
        super(StorageRegistry.STAKE_BE.get(), pos, state);
    }

    @Nullable
    public BlockPos partner() { return partner; }

    public int height() { return height; }

    /** The stake that draws the outline: of the pair, the one with the smaller position key. */
    public boolean drawsOutline() { return partner != null && worldPosition.asLong() < partner.asLong(); }

    /** The stockpile's volume in world space, or null when this stake is unpaired. */
    @Nullable
    public AABB volume() {
        if (partner == null) return null;
        BlockPos p = worldPosition;
        return new AABB(Math.min(p.getX(), partner.getX()), p.getY(), Math.min(p.getZ(), partner.getZ()),
                Math.max(p.getX(), partner.getX()) + 1, p.getY() + height, Math.max(p.getZ(), partner.getZ()) + 1);
    }

    void pair(@Nullable BlockPos other, int h) {
        partner = other;
        height = other == null ? 0 : h;
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (partner != null) {
            tag.putLong("partner", partner.asLong());
            tag.putInt("height", height);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        partner = tag.contains("partner") ? BlockPos.of(tag.getLong("partner")) : null;
        height = tag.getInt("height");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
