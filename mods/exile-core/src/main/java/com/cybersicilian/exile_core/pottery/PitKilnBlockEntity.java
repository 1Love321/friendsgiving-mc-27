package com.cybersicilian.exile_core.pottery;

import com.cybersicilian.exile_core.keep.KeepsState;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.BURNING;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.FIRED;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.FUELLED;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.GRASS;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.LIT;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.PIECES;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.STAGE;
import static com.cybersicilian.exile_core.pottery.PitKilnBlock.STICKS;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A pit kiln's contents: up to four pieces, the fill (kept so breaking an unlit kiln hands it back), and the burn,
 * which only counts down while loaded. Firing trains nothing (By hand tab).
 */
@KeepsState.Exempt("A worksite built in place from fuel and pieces; breaking it returns them, there is no kiln item.")
public class PitKilnBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;
    public static final int GRASS_NEEDED = 2, STICKS_NEEDED = 4, FUEL_NEEDED = 4;
    /** Most of a day, when the pieces don't say. */
    public static final int DEFAULT_TICKS = 16000;
    private static final ResourceLocation ASH = ResourceLocation.fromNamespaceAndPath("supplementaries", "ash");

    private final NonNullList<ItemStack> pieces = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final NonNullList<ItemStack> fill = NonNullList.withSize(GRASS_NEEDED + STICKS_NEEDED + FUEL_NEEDED, ItemStack.EMPTY);
    private int burnLeft;
    private int burnTotal;

    public PitKilnBlockEntity(BlockPos pos, BlockState state) {
        super(PotteryRegistry.PIT_KILN_BE.get(), pos, state);
    }

    public NonNullList<ItemStack> pieces() { return pieces; }

    public int fills() {
        int n = 0;
        for (ItemStack s : fill) if (!s.isEmpty()) n++;
        return n;
    }

    /** Share of the burn done, 0 to 1 (for the status line). */
    public float progress() { return burnTotal <= 0 ? 0f : 1f - (float) burnLeft / burnTotal; }

    private int stage() { return getBlockState().getValue(STAGE); }

    private void setStage(int stage, boolean lit) {
        if (level == null) return;
        level.setBlock(worldPosition, getBlockState().setValue(STAGE, stage).setValue(LIT, lit), Block.UPDATE_ALL);
        changed();
    }

    /** Sets one piece in (the server checks the firing table; the item tag is only the client's hint). */
    public boolean addPiece(ServerPlayer player, ItemStack stack) {
        if (stage() != PIECES || fills() > 0) return false;
        if (PotteryTables.firing(stack) == null) {
            player.displayClientMessage(Component.translatable("exile_core.pottery.kiln.wont_fire"), true);
            return false;
        }
        for (int i = 0; i < SLOTS; i++) {
            if (pieces.get(i).isEmpty()) {
                pieces.set(i, stack.copyWithCount(1));
                if (!player.getAbilities().instabuild) stack.shrink(1);
                changed();
                return true;
            }
        }
        player.displayClientMessage(Component.translatable("exile_core.pottery.kiln.full"), true);
        return false;
    }

    /** Dry grass, then sticks, then fuel. */
    public void addFill(ServerPlayer player, ItemStack stack) {
        int stage = stage();
        if (stage == PIECES && isEmpty()) {
            player.displayClientMessage(Component.translatable("exile_core.pottery.kiln.no_pieces"), true);
            return;
        }
        int slot = -1;
        for (int i = 0; i < fill.size() && slot < 0; i++) if (fill.get(i).isEmpty()) slot = i;
        if (slot < 0) return;
        fill.set(slot, stack.copyWithCount(1));
        if (!player.getAbilities().instabuild) stack.shrink(1);
        int n = fills();
        if (level != null) level.playSound(null, worldPosition, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.7f, 1f);
        if (stage == PIECES && n >= GRASS_NEEDED) setStage(GRASS, false);
        else if (stage == GRASS && n >= GRASS_NEEDED + STICKS_NEEDED) setStage(STICKS, false);
        else if (stage == STICKS && n >= GRASS_NEEDED + STICKS_NEEDED + FUEL_NEEDED) setStage(FUELLED, false);
        else changed();
    }

    public boolean light(ServerPlayer player) {
        if (level == null || stage() != FUELLED) return false;
        if (!PitKilnBlock.lined(level, worldPosition)) {
            player.displayClientMessage(Component.translatable("exile_core.pottery.kiln.not_lined"), true);
            return false;
        }
        if (level.isRainingAt(worldPosition.above())) {
            player.displayClientMessage(Component.translatable("exile_core.pottery.kiln.rain"), true);
            return false;
        }
        int ticks = 0;
        for (ItemStack s : pieces) {
            PotteryTables.Firing f = PotteryTables.firing(s);
            if (f != null) ticks = Math.max(ticks, f.ticks());
        }
        burnTotal = ticks > 0 ? ticks : DEFAULT_TICKS;
        burnLeft = burnTotal;
        level.playSound(null, worldPosition, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1f, 1f);
        setStage(BURNING, true);
        player.displayClientMessage(Component.translatable("exile_core.pottery.kiln.lit"), true);
        return true;
    }

    private boolean isEmpty() {
        for (ItemStack s : pieces) if (!s.isEmpty()) return false;
        return true;
    }

    /** An empty hand: take a piece back (before the fill goes in) or a fired piece out; otherwise the status. */
    public void handUse(ServerPlayer player) {
        int stage = stage();
        if ((stage == PIECES && fills() == 0) || stage == FIRED) {
            for (int i = SLOTS - 1; i >= 0; i--) {
                ItemStack s = pieces.get(i);
                if (s.isEmpty()) continue;
                pieces.set(i, ItemStack.EMPTY);
                if (!player.getInventory().add(s)) player.drop(s, false);
                if (isEmpty() && level != null) {
                    BlockState after = Blocks.AIR.defaultBlockState();
                    if (stage == FIRED && BuiltInRegistries.BLOCK.containsKey(ASH)) after = BuiltInRegistries.BLOCK.get(ASH).defaultBlockState();
                    level.setBlock(worldPosition, after, Block.UPDATE_ALL);
                } else {
                    changed();
                }
                return;
            }
        }
        Component msg = switch (stage) {
            case PIECES -> Component.translatable("exile_core.pottery.kiln.needs_grass", GRASS_NEEDED - fills());
            case GRASS -> Component.translatable("exile_core.pottery.kiln.needs_sticks", GRASS_NEEDED + STICKS_NEEDED - fills());
            case STICKS -> Component.translatable("exile_core.pottery.kiln.needs_fuel", GRASS_NEEDED + STICKS_NEEDED + FUEL_NEEDED - fills());
            case FUELLED -> Component.translatable("exile_core.pottery.kiln.ready");
            default -> Component.translatable("exile_core.pottery.kiln.burning", Math.round(progress() * 100));
        };
        player.displayClientMessage(msg, true);
    }

    /** Breaking the kiln: the pieces always come back (unfired if it was still burning); the fill only unlit. */
    void dropAll(boolean withFill) {
        if (level == null) return;
        for (ItemStack s : pieces) if (!s.isEmpty()) Block.popResource(level, worldPosition, s.copy());
        if (withFill) for (ItemStack s : fill) if (!s.isEmpty()) Block.popResource(level, worldPosition, s.copy());
        pieces.clear();
        fill.clear();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PitKilnBlockEntity kiln) {
        if (state.getValue(STAGE) != BURNING) return;
        long t = level.getGameTime();
        if (t % 20 == 0 && level.isRainingAt(pos.above())) {
            kiln.douse();
            return;
        }
        if (t % 100 == 0) kiln.embers();
        if (--kiln.burnLeft <= 0) kiln.fire();
        else if (t % 200 == 0) kiln.setChanged();
    }

    /** Rain puts it out: the fuel is spent and the pieces stay as they were. */
    private void douse() {
        fill.clear();
        burnLeft = 0;
        if (level != null) level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1f, 1f);
        setStage(PIECES, false);
    }

    /** Embers can catch nearby wood: now and then a spark lands on an open spot next to something that burns. */
    private void embers() {
        if (level == null || !level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) return;
        if (level.random.nextInt(4) != 0) return;
        BlockPos p = worldPosition.offset(level.random.nextInt(5) - 2, level.random.nextInt(3), level.random.nextInt(5) - 2);
        if (p.equals(worldPosition) || !level.isEmptyBlock(p)) return;
        for (Direction d : Direction.values()) {
            BlockPos n = p.relative(d);
            if (level.getBlockState(n).isFlammable(level, n, d.getOpposite())) {
                level.setBlockAndUpdate(p, BaseFireBlock.getState(level, p));
                return;
            }
        }
    }

    private void fire() {
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = pieces.get(i);
            PotteryTables.Firing f = PotteryTables.firing(s);
            if (f != null) pieces.set(i, new ItemStack(BuiltInRegistries.ITEM.get(f.result()), f.count() * s.getCount()));
        }
        fill.clear();
        burnLeft = 0;
        if (level != null) level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 0.8f);
        setStage(FIRED, false);
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    // --- saving ----------------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("pieces", ContainerHelper.saveAllItems(new CompoundTag(), pieces, registries));
        tag.put("fill", ContainerHelper.saveAllItems(new CompoundTag(), fill, registries));
        tag.putInt("burn_left", burnLeft);
        tag.putInt("burn_total", burnTotal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        pieces.clear();
        fill.clear();
        ContainerHelper.loadAllItems(tag.getCompound("pieces"), pieces, registries);
        ContainerHelper.loadAllItems(tag.getCompound("fill"), fill, registries);
        burnLeft = tag.getInt("burn_left");
        burnTotal = tag.getInt("burn_total");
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
