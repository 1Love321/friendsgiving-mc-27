package com.cybersicilian.exile_core.food;

import com.cybersicilian.exile.rules.Cuisine;
import com.cybersicilian.exile.rules.FoodTier;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * The food system's own player state (food tab: Food-variety hearts). Calories and the stomach stay in PlayerData;
 * cooking firsts live in the player's skill Progress. This holds every dish ever eaten, the table effects active from
 * dishes eaten (Skills and perks tab: dishes carry table effects; read through {@link TableEffects}) and the
 * starvation clock.
 */
public final class FoodState implements INBTSerializable<CompoundTag> {
    private final Map<String, FoodTier> eatenEver = new LinkedHashMap<>();
    /** Active table effects: effect id to the game tick it ends. */
    private final Map<String, Long> tableEffects = new LinkedHashMap<>();
    private long secondsStarving;

    /** Records a dish eaten; returns true the first time. Raw food is not a dish and is not recorded. */
    public boolean recordEaten(String foodId, FoodTier tier) {
        if (!tier.isDish()) return false;
        FoodTier old = eatenEver.get(foodId);
        if (old != null && old.ordinal() >= tier.ordinal()) return false;
        eatenEver.put(foodId, tier);
        return old == null;
    }

    public Map<String, FoodTier> eatenEver() { return eatenEver; }

    /** Records a table effect from a dish; a later end time replaces an earlier one. */
    public void addTableEffect(Cuisine.TableEffect effect) {
        tableEffects.merge(effect.effect(), effect.untilTick(), Math::max);
    }

    public boolean hasTableEffect(String id, long nowTick) {
        Long until = tableEffects.get(id);
        return until != null && until > nowTick;
    }

    /** The table effects still active at {@code nowTick}, dropping the ones that ended. */
    public Map<String, Long> activeTableEffects(long nowTick) {
        tableEffects.values().removeIf(until -> until <= nowTick);
        return tableEffects;
    }

    public double varietyHearts() { return Cuisine.varietyHearts(Cuisine.heartPoints(eatenEver), ExileFood.CFG); }

    /** Counts a second at zero calories (or resets the clock); returns the seconds starving so far. */
    public long tickStarving(boolean empty) {
        secondsStarving = empty ? secondsStarving + 1 : 0;
        return secondsStarving;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        CompoundTag eaten = new CompoundTag();
        eatenEver.forEach((k, v) -> eaten.putString(k, v.id()));
        tag.put("eaten", eaten);
        CompoundTag effects = new CompoundTag();
        tableEffects.forEach(effects::putLong);
        tag.put("table_effects", effects);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        eatenEver.clear();
        CompoundTag eaten = tag.getCompound("eaten");
        for (String k : eaten.getAllKeys()) FoodTier.byId(eaten.getString(k)).ifPresent(t -> eatenEver.put(k, t));
        tableEffects.clear();
        CompoundTag effects = tag.getCompound("table_effects");
        for (String k : effects.getAllKeys()) tableEffects.put(k, effects.getLong(k));
    }
}
