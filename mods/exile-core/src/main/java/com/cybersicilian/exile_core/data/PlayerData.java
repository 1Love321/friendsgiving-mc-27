package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile.rules.CalorieReserve;
import com.cybersicilian.exile.rules.FoodTier;
import com.cybersicilian.exile.rules.HomeScore;
import com.cybersicilian.exile.rules.Nutrients;
import com.cybersicilian.exile.rules.RulesConfig;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.Stomach;
import com.cybersicilian.exile.rules.XpCurve;
import com.cybersicilian.exile.rules.XpMultiplier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** Everything Exile Core keeps on a player: skill XP, calories, the stomach and scanned rooms. */
public final class PlayerData implements INBTSerializable<CompoundTag> {
    public static final RulesConfig CFG = RulesConfig.DEFAULTS;
    private static final int MAX_ROOMS = 8;

    private final EnumMap<Skill, Long> xp = new EnumMap<>(Skill.class);
    private CalorieReserve calories = new CalorieReserve(CFG.maxCalories(), CFG.maxCalories() / 2.0);
    private Stomach stomach = new Stomach(CFG);
    /** Scanned room scores keyed by the room's start position (BlockPos.asLong). */
    private final Map<Long, Double> rooms = new LinkedHashMap<>();
    private int frameTier;

    public long xp(Skill s) { return xp.getOrDefault(s, 0L); }

    public int level(Skill s) { return XpCurve.levelForXp(xp(s)); }

    /** Adds XP and returns the new level if it went up, else 0. */
    public int addXp(Skill s, long amount) {
        if (amount <= 0) return 0;
        int before = level(s);
        xp.merge(s, amount, Long::sum);
        int after = level(s);
        return after > before ? after : 0;
    }

    public CalorieReserve calories() { return calories; }

    public Stomach stomach() { return stomach; }

    public void recordRoom(long key, double score) {
        rooms.remove(key);
        rooms.put(key, score);
        while (rooms.size() > MAX_ROOMS) rooms.remove(rooms.keySet().iterator().next());
    }

    public double homeScore() { return HomeScore.homeScore(new ArrayList<>(rooms.values())); }

    public double homeMultiplier() { return HomeScore.homeMultiplier(homeScore(), CFG); }

    public double mealsMultiplier() { return stomach.mealsMultiplier(); }

    public double multiplier() { return XpMultiplier.of(mealsMultiplier(), homeMultiplier(), CFG); }

    public int frameTier() { return frameTier; }

    public void setFrameTier(int tier) { frameTier = Math.max(frameTier, tier); }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        CompoundTag xpTag = new CompoundTag();
        xp.forEach((s, v) -> xpTag.putLong(s.id(), v));
        tag.put("xp", xpTag);
        tag.putDouble("calories", calories.calories());
        ListTag meals = new ListTag();
        for (Stomach.Entry e : stomach.entries()) {
            CompoundTag m = new CompoundTag();
            m.putString("food", e.foodId());
            m.putDouble("cal", e.calories());
            Nutrients n = e.nutrients();
            m.putDouble("c", n.carbs());
            m.putDouble("p", n.protein());
            m.putDouble("f", n.fat());
            m.putDouble("v", n.vitamins());
            m.putString("t", e.tier().id());
            meals.add(m);
        }
        tag.put("stomach", meals);
        ListTag roomList = new ListTag();
        rooms.forEach((k, v) -> {
            CompoundTag r = new CompoundTag();
            r.putLong("at", k);
            r.putDouble("score", v);
            roomList.add(r);
        });
        tag.put("rooms", roomList);
        tag.putInt("frame", frameTier);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        xp.clear();
        CompoundTag xpTag = tag.getCompound("xp");
        for (Skill s : Skill.values()) if (xpTag.contains(s.id())) xp.put(s, xpTag.getLong(s.id()));
        calories = new CalorieReserve(CFG.maxCalories(), tag.contains("calories") ? tag.getDouble("calories") : CFG.maxCalories() / 2.0);
        stomach = new Stomach(CFG);
        ListTag meals = tag.getList("stomach", Tag.TAG_COMPOUND);
        for (int i = 0; i < meals.size(); i++) {
            CompoundTag m = meals.getCompound(i);
            stomach.restore(new Stomach.Entry(m.getString("food"), m.getDouble("cal"),
                    new Nutrients(m.getDouble("c"), m.getDouble("p"), m.getDouble("f"), m.getDouble("v")),
                    FoodTier.byId(m.getString("t")).orElse(FoodTier.RAW)));
        }
        rooms.clear();
        ListTag roomList = tag.getList("rooms", Tag.TAG_COMPOUND);
        for (int i = 0; i < roomList.size(); i++) {
            CompoundTag r = roomList.getCompound(i);
            rooms.put(r.getLong("at"), r.getDouble("score"));
        }
        frameTier = tag.getInt("frame");
    }

    public List<String> summaryLines() {
        List<String> out = new ArrayList<>();
        out.add(String.format("Calories %.0f / %d", calories.calories(), calories.max()));
        out.add(String.format("Meals x%.2f  Home x%.2f  =  x%.2f", mealsMultiplier(), homeMultiplier(), multiplier()));
        for (Skill s : Skill.values()) out.add(String.format("%-12s %2d  (%d xp)", s.id(), level(s), xp(s)));
        return out;
    }
}
