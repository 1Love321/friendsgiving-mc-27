package com.cybersicilian.exile_tinkers.forge;

import com.cybersicilian.exile.rules.forging.ForgeMove;
import com.cybersicilian.exile.rules.forging.ForgeQuality;
import com.cybersicilian.exile.rules.forging.Temper;
import com.cybersicilian.exile.rules.forging.WorkBar;
import com.cybersicilian.exile_core.keep.KeepsState;
import com.cybersicilian.exile_tinkers.act0.TinkersParts;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The piece on the anvil: one stack of ingots of one metal, carrying its own {@link Heat} and, once struck, its
 * {@link Work}. All forging state lives on that stack, so lifting the piece keeps it. Strikes are server side; the
 * stack goes to the client for the renderer.
 */
@KeepsState.Exempt("A worksite: metal laid on an anvil; breaking it drops the metal with its work.")
public class WorkpieceBlockEntity extends BlockEntity {
    /** Ticks between strikes: holding use repeats every 4, so a held hammer rings every other repeat. */
    public static final int STRIKE_TICKS = 8;

    public enum Strike { NONE, STRUCK, DONE }

    private ItemStack piece = ItemStack.EMPTY;
    private long lastStrike = Long.MIN_VALUE / 2;

    public WorkpieceBlockEntity(BlockPos pos, BlockState state) {
        super(Forge.WORKPIECE_ENTITY.get(), pos, state);
    }

    public ItemStack piece() {
        return piece;
    }

    /** Sets a freshly laid piece. */
    void lay(ItemStack metal, long now) {
        piece = metal.copy();
        sync(now);
    }

    /** Lifts the piece off (work and heat kept) and leaves the block empty. */
    public ItemStack takePiece() {
        ItemStack out = piece;
        piece = ItemStack.EMPTY;
        setChanged();
        return out;
    }

    /** Adds one more ingot of the same metal before the first strike; true when it went on. */
    boolean add(ServerPlayer player, ItemStack held, long now) {
        Optional<ForgeTable.Metal> metal = ForgeTable.metalFor(piece);
        if (metal.isEmpty() || held.has(Forge.FORGED.get()) || ForgeTable.metalFor(held).filter(metal.get()::equals).isEmpty()) {
            return false;
        }
        if (piece.has(Forge.WORK.get())) {
            player.displayClientMessage(Component.translatable("exile_tinkers.forging.already_worked"), true);
            return true;
        }
        double here = Heat.of(piece, now) * piece.getCount();
        double added = Heat.of(held, now);
        ItemStack one = held.split(1);
        piece.grow(one.getCount());
        Heat.set(piece, (here + added) / piece.getCount(), now, Smith.heatRetention(player));
        level.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        player.displayClientMessage(status(now), true);
        sync(now);
        return true;
    }

    /** Sneak-use: turns to the next part this much metal can make. Refused once the work has begun. */
    void cycle(ServerPlayer player, long now) {
        Optional<ForgeTable.Metal> metal = ForgeTable.metalFor(piece);
        if (metal.isEmpty()) {
            return;
        }
        Work work = piece.get(Forge.WORK.get());
        if (work != null && work.started()) {
            player.displayClientMessage(Component.translatable("exile_tinkers.forging.already_worked"), true);
            return;
        }
        List<ForgeTable.Part> parts = ForgeTable.partsFor(metal.get());
        if (parts.isEmpty()) {
            player.displayClientMessage(Component.translatable("exile_tinkers.forging.no_parts"), true);
            return;
        }
        int at = -1;
        for (int i = 0; work != null && i < parts.size(); i++) {
            if (parts.get(i).id().equals(work.part())) {
                at = i;
            }
        }
        begin(parts.get((at + 1) % parts.size()), now);
        player.displayClientMessage(status(now), true);
        level.playSound(null, worldPosition, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.6F, 1.3F);
    }

    /** Starts (or restarts, before the first strike) the work on a part: a fresh target for this anvil. */
    private Work begin(ForgeTable.Part part, long now) {
        long seed = worldPosition.asLong() * 31 + part.id().hashCode() * 17L + now;
        int target = WorkBar.target(seed);
        Work work = new Work(part.id(), 0, target, 0, WorkBar.minMoves(0, target, part.finish()), "");
        piece.set(Forge.WORK.get(), work);
        sync(now);
        return work;
    }

    /** One hammer strike in the zone of {@code move}. */
    public Strike strike(ServerPlayer player, ForgeMove move, long now) {
        Optional<ForgeTable.Metal> found = ForgeTable.metalFor(piece);
        Optional<ForgeTable.Anvil> anvil = ForgeTable.anvilAt(level.getBlockState(worldPosition.below()));
        if (found.isEmpty() || anvil.isEmpty()) {
            return Strike.NONE;
        }
        ForgeTable.Metal metal = found.get();
        if (anvil.get().tier() < metal.anvil()) {
            player.displayClientMessage(Component.translatable("exile_tinkers.forging.anvil_too_soft",
                    piece.getHoverName()), true);
            return Strike.NONE;
        }
        if (now - lastStrike < STRIKE_TICKS) {
            return Strike.NONE;
        }
        Work work = piece.get(Forge.WORK.get());
        Optional<ForgeTable.Part> part = work == null ? firstFitting(metal) : ForgeTable.part(work.part());
        if (part.isEmpty()) {
            player.displayClientMessage(Component.translatable("exile_tinkers.forging.no_parts"), true);
            return Strike.NONE;
        }
        if (piece.getCount() < part.get().ingots()) {
            player.displayClientMessage(Component.translatable("exile_tinkers.forging.needs_ingots",
                    part.get().ingots(), partName(part.get())), true);
            return Strike.NONE;
        }
        if (work == null) {
            work = begin(part.get(), now);
        }
        double temp = Heat.of(piece, now);
        int weight = 1;
        ServerLevel server = (ServerLevel) level;
        if (temp < metal.workTemp()) {
            if (!metal.coldWork()) {
                level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, 1.8F);
                player.displayClientMessage(Component.translatable("exile_tinkers.forging.too_cold",
                        (int) temp, (int) metal.workTemp()), true);
                lastStrike = now;
                return Strike.NONE;
            }
            weight = 2;
        }
        lastStrike = now;
        int value = WorkBar.apply(work.value(), move);
        work = work.struck(move, value, weight);
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F,
                0.9F + server.random.nextFloat() * 0.3F);
        if (temp >= WorkpieceBlock.GLOW_AT) {
            server.sendParticles(ParticleTypes.LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 0.15,
                    worldPosition.getZ() + 0.5, 2, 0.15, 0.02, 0.15, 0.0);
        }
        if (WorkBar.done(value, work.target(), move, part.get().finish())) {
            finish(player, metal, part.get(), work, anvil.get(), now);
            return Strike.DONE;
        }
        piece.set(Forge.WORK.get(), work);
        sync(now);
        player.displayClientMessage(status(now), true);
        return Strike.STRUCK;
    }

    private Optional<ForgeTable.Part> firstFitting(ForgeTable.Metal metal) {
        return ForgeTable.partsFor(metal).stream().filter(p -> p.ingots() <= piece.getCount()).findFirst();
    }

    private void finish(ServerPlayer player, ForgeTable.Metal metal, ForgeTable.Part part, Work work,
                        ForgeTable.Anvil anvil, long now) {
        ForgeQuality grade = ForgeQuality.grade(work.minMoves(), work.strikes(), Smith.qualityGrades(player),
                anvil.cap(), Smith.masterworkRoll(player));
        ItemStack made = TinkersParts.part(part.result(), metal.material());
        if (made.isEmpty()) {
            return;
        }
        Optional<Temper> temper = metal.treatment() == ForgeTable.Treatment.QUENCH ? Optional.of(Temper.SOFT)
                : Optional.empty();
        made.set(Forge.FORGED.get(), new Forged(grade, temper, player.getGameProfile().getName(), metal.id()));
        Heat heat = piece.get(Forge.HEAT.get());
        if (heat != null) {
            made.set(Forge.HEAT.get(), heat);
        }
        ItemStack rest = piece.copyWithCount(piece.getCount() - part.ingots());
        rest.remove(Forge.WORK.get());
        piece = ItemStack.EMPTY;
        give(player, made);
        if (!rest.isEmpty()) {
            give(player, rest);
        }
        Smith.train(player, part.id() + "/" + metal.id(), part.ingots(), grade.ordinal());
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.9F, 1.4F);
        player.displayClientMessage(Component.translatable("exile_tinkers.forging.done",
                Component.translatable("exile_tinkers.forging.quality." + grade.id()), made.getHoverName()), true);
        level.removeBlock(worldPosition, false);
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    /** The action-bar line: the part, the bar and target, the last move and the finish, the heat. */
    public Component status(long now) {
        Work work = piece.get(Forge.WORK.get());
        int temp = (int) Heat.of(piece, now);
        Optional<ForgeTable.Part> part = work == null ? Optional.empty() : ForgeTable.part(work.part());
        if (work == null || part.isEmpty()) {
            return Component.translatable("exile_tinkers.forging.status_idle", piece.getCount(),
                    piece.getHoverName(), temp);
        }
        Component last = work.lastMove().<Component>map(m -> Component.translatable("exile_tinkers.forging.move." + m.id()))
                .orElse(Component.literal("-"));
        return Component.translatable("exile_tinkers.forging.status", partName(part.get()), work.value(),
                work.target(), last, Component.translatable("exile_tinkers.forging.move." + part.get().finish().id()),
                temp);
    }

    static Component partName(ForgeTable.Part part) {
        return part.result().getDescription();
    }

    private void sync(long now) {
        setChanged();
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        boolean glowing = !piece.isEmpty() && Heat.of(piece, now) >= WorkpieceBlock.GLOW_AT;
        if (state.hasProperty(WorkpieceBlock.GLOWING) && state.getValue(WorkpieceBlock.GLOWING) != glowing) {
            level.setBlock(worldPosition, state.setValue(WorkpieceBlock.GLOWING, glowing), Block.UPDATE_ALL);
        } else {
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!piece.isEmpty()) {
            tag.put("Piece", piece.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        piece = tag.contains("Piece") ? ItemStack.parse(registries, tag.getCompound("Piece")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
