package com.cybersicilian.exile_core.food.campfire;

import com.cybersicilian.exile.rules.FireRules;
import com.cybersicilian.exile_core.fire.FuelTable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A campfire's fuel store (Design tab, By hand: Fire; Ian, 2026-11-29: "campfires should burn out in the rain or
 * unless you provide fuel"). Vanilla's {@link CampfireBlockEntity} carries it through {@code CampfireFuelMixin},
 * which implements this interface, saves it with the block entity ({@code exile_fuel}, {@code exile_burning}) and
 * sends it in the update tag so the client can size the flames.
 *
 * <p>Energy is the same unit as the pit kiln's ({@link FireRules}: one furnace burn tick). Lighting it gives a small
 * store (about two minutes); using anything that burns on it adds its burn value up to a cap; while lit it spends one
 * unit every {@code ticks_per_unit} ticks, and at zero it goes out, a cold campfire again. Rain still douses it
 * ({@code CampfireRainMixin}); the fuel left stays laid for the next light.
 */
public interface CampfireFuel {
    int exile$fuel();

    void exile$setFuel(int fuel);

    /** Whether this fire has had its lighting store (cleared each tick it sits unlit). */
    boolean exile$burning();

    void exile$setBurning(boolean burning);

    static CampfireFuel of(CampfireBlockEntity be) { return (CampfireFuel) (Object) be; }

    /**
     * One server tick of a lit campfire: the first tick after lighting adds the light's store, then the fire spends
     * fuel and goes out at zero. Returns true when it went out (the caller skips the rest of the tick).
     */
    static boolean burnTick(Level level, BlockPos pos, BlockState state, CampfireBlockEntity be) {
        CampfireFuel f = of(be);
        int fuel = f.exile$fuel();
        int bandBefore = FireRules.campfireBand(fuel);
        if (!f.exile$burning()) {
            f.exile$setBurning(true);
            fuel = FireRules.add(fuel, FuelTable.campfireLightEnergy(), FuelTable.campfireMaxEnergy());
        }
        if (level.getGameTime() % FuelTable.campfireTicksPerUnit() == 0) fuel = Math.max(0, fuel - 1);
        if (fuel != f.exile$fuel()) {
            f.exile$setFuel(fuel);
            be.setChanged();
        }
        if (fuel <= 0) {
            goOut(level, pos, state, be);
            return true;
        }
        if (FireRules.campfireBand(fuel) != bandBefore) sync(level, pos, state);
        return false;
    }

    /** Burnt down: unlit, still a campfire, nothing left to burn. */
    static void goOut(Level level, BlockPos pos, BlockState state, CampfireBlockEntity be) {
        CampfireFuel f = of(be);
        f.exile$setFuel(0);
        f.exile$setBurning(false);
        CampfireBlock.dowse(null, level, pos, state);
        level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.4f);
        be.setChanged();
    }

    /** Sends the store to watching clients (for the flames). */
    static void sync(Level level, BlockPos pos, BlockState state) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) be.setChanged();
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }
}
