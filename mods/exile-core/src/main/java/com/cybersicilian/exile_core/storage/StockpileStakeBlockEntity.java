package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile_core.keep.KeepsState;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A stake's copy of its stockpile for the client: the partner stake, the live height, and the tally the slate shows
 * (spaces filled of the total, and the most-stocked kinds). The level's {@link StockpileData} and the blocks
 * themselves are the record; {@link StockpileWatcher} refreshes this copy whenever a block in the stockpile changes.
 */
@KeepsState.Exempt("Only a client mirror of the level's stockpile record (StockpileData) and the blocks standing in it; the stake itself holds nothing.")
public final class StockpileStakeBlockEntity extends BlockEntity {
    /** One line of the slate: a kind of block and how many are stored. */
    public record TallyLine(Item item, int count) {}

    /** How many kinds the slate has room for. */
    public static final int SLATE_LINES = 3;

    @Nullable private BlockPos partner;
    private int height;
    private boolean outside;
    private int used, capacity, kinds;
    private List<TallyLine> lines = List.of();

    public StockpileStakeBlockEntity(BlockPos pos, BlockState state) {
        super(StorageRegistry.STAKE_BE.get(), pos, state);
    }

    @Nullable
    public BlockPos partner() { return partner; }

    public int height() { return height; }

    public int used() { return used; }

    public int capacity() { return capacity; }

    public int kinds() { return kinds; }

    public List<TallyLine> lines() { return lines; }

    /** The stake that draws the cordon and carries the slate: of the pair, the one with the smaller position key. */
    public boolean drawsOutline() { return partner != null && worldPosition.asLong() < partner.asLong(); }

    /** Whether the stakes stand outside the stockpile (the current form) or at corners inside it (the old form). */
    public boolean outside() { return outside; }

    /** The stockpile's storage volume in world space, or null when this stake is unpaired. */
    @Nullable
    public AABB volume() {
        if (partner == null) return null;
        BlockPos p = worldPosition;
        int in = outside ? 1 : 0;
        return new AABB(Math.min(p.getX(), partner.getX()) + in, p.getY(), Math.min(p.getZ(), partner.getZ()) + in,
                Math.max(p.getX(), partner.getX()) + 1 - in, p.getY() + height, Math.max(p.getZ(), partner.getZ()) + 1 - in);
    }

    void pair(@Nullable BlockPos other, int h, boolean stakesOutside) {
        partner = other;
        height = other == null ? 0 : h;
        outside = other != null && stakesOutside;
        if (other == null) {
            used = capacity = kinds = 0;
            lines = List.of();
        }
        changed();
    }

    /** The watcher's re-measure: the live height and the tally. Sends an update only when something changed. */
    void sync(int h, int used, int capacity, int kinds, List<TallyLine> lines) {
        if (partner == null) return;
        List<TallyLine> top = lines.size() > SLATE_LINES ? List.copyOf(lines.subList(0, SLATE_LINES)) : List.copyOf(lines);
        if (h == height && used == this.used && capacity == this.capacity && kinds == this.kinds && top.equals(this.lines)) return;
        height = h;
        this.used = used;
        this.capacity = capacity;
        this.kinds = kinds;
        this.lines = top;
        changed();
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        // Blocks may have changed while this chunk was unloaded; re-measure once it is back.
        if (partner != null && level instanceof ServerLevel sl) StockpileWatcher.schedule(sl, worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (partner != null) {
            tag.putLong("partner", partner.asLong());
            tag.putInt("height", height);
            if (outside) tag.putBoolean("outside", true);
            tag.putInt("tally_used", used);
            tag.putInt("tally_capacity", capacity);
            tag.putInt("tally_kinds", kinds);
            ListTag list = new ListTag();
            for (TallyLine l : lines) {
                CompoundTag t = new CompoundTag();
                t.putString("id", BuiltInRegistries.ITEM.getKey(l.item()).toString());
                t.putInt("n", l.count());
                list.add(t);
            }
            tag.put("tally", list);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        partner = tag.contains("partner") ? BlockPos.of(tag.getLong("partner")) : null;
        height = tag.getInt("height");
        outside = tag.getBoolean("outside");
        used = tag.getInt("tally_used");
        capacity = tag.getInt("tally_capacity");
        kinds = tag.getInt("tally_kinds");
        List<TallyLine> read = new ArrayList<>();
        ListTag list = tag.getList("tally", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && read.size() < SLATE_LINES; i++) {
            CompoundTag t = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(t.getString("id"));
            Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
            if (item != Items.AIR) read.add(new TallyLine(item, t.getInt("n")));
        }
        lines = List.copyOf(read);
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
