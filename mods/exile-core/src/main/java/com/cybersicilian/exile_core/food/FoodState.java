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
 * dish boosts and cooking firsts live in the player's skill Progress (one place for every boost and first). This holds
 * every dish ever eaten and the starvation clock.
 */
public final class FoodState implements INBTSerializable<CompoundTag> {
    private final Map<String, FoodTier> eatenEver = new LinkedHashMap<>();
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
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        eatenEver.clear();
        CompoundTag eaten = tag.getCompound("eaten");
        for (String k : eaten.getAllKeys()) FoodTier.byId(eaten.getString(k)).ifPresent(t -> eatenEver.put(k, t));
    }
}
