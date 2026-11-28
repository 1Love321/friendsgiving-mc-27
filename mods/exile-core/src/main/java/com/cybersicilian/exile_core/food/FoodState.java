package com.cybersicilian.exile_core.food;

import com.cybersicilian.exile.rules.Cuisine;
import com.cybersicilian.exile.rules.FoodTier;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.SkillRules;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * The food system's own player state (food tab: Food-variety hearts; Skills and perks tab: dish boosts, firsts).
 * Calories and the stomach stay in PlayerData; this holds every dish ever eaten, the dishes ever cooked, the active
 * dish boosts and the starvation clock.
 */
public final class FoodState implements INBTSerializable<CompoundTag> {
    private final Map<String, FoodTier> eatenEver = new LinkedHashMap<>();
    private final Set<String> cookedEver = new HashSet<>();
    private final EnumMap<Skill, SkillRules.Boost> boosts = new EnumMap<>(Skill.class);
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

    /** Records a dish cooked; returns true the first time (firsts pay five times). */
    public boolean recordCooked(String foodId) { return cookedEver.add(foodId); }

    public void addBoost(SkillRules.Boost b, long now) { boosts.put(b.skill(), Cuisine.stronger(boosts.get(b.skill()), b, now)); }

    /** The active dish boost on a skill (0 when none). */
    public int boost(Skill skill, long now) {
        SkillRules.Boost b = boosts.get(skill);
        return b == null || b.untilTick() <= now ? 0 : b.amount();
    }

    public Map<Skill, SkillRules.Boost> boosts() { return boosts; }

    public void pruneBoosts(long now) { boosts.values().removeIf(b -> b.untilTick() <= now); }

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
        ListTag cooked = new ListTag();
        for (String s : cookedEver) cooked.add(StringTag.valueOf(s));
        tag.put("cooked", cooked);
        ListTag boostList = new ListTag();
        for (SkillRules.Boost b : boosts.values()) {
            CompoundTag t = new CompoundTag();
            t.putString("skill", b.skill().id());
            t.putInt("amount", b.amount());
            t.putLong("until", b.untilTick());
            boostList.add(t);
        }
        tag.put("boosts", boostList);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        eatenEver.clear();
        CompoundTag eaten = tag.getCompound("eaten");
        for (String k : eaten.getAllKeys()) FoodTier.byId(eaten.getString(k)).ifPresent(t -> eatenEver.put(k, t));
        cookedEver.clear();
        ListTag cooked = tag.getList("cooked", Tag.TAG_STRING);
        for (int i = 0; i < cooked.size(); i++) cookedEver.add(cooked.getString(i));
        boosts.clear();
        ListTag boostList = tag.getList("boosts", Tag.TAG_COMPOUND);
        for (int i = 0; i < boostList.size(); i++) {
            CompoundTag t = boostList.getCompound(i);
            Skill.byId(t.getString("skill")).filter(SkillRules.BoostSource.DISH::canBoost).ifPresent(s ->
                    boosts.put(s, new SkillRules.Boost(s, Math.max(1, Math.min(SkillRules.MAX_BOOST, t.getInt("amount"))),
                            SkillRules.BoostSource.DISH, t.getLong("until"))));
        }
    }
}
