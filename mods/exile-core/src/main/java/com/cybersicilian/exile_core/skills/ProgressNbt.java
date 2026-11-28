package com.cybersicilian.exile_core.skills;

import com.cybersicilian.exile.rules.Attribute;
import com.cybersicilian.exile.rules.Progress;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.SkillRules;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** Saves and loads a player's {@link Progress}. */
public final class ProgressNbt {
    private ProgressNbt() {}

    public static CompoundTag write(Progress p) {
        CompoundTag t = new CompoundTag();
        CompoundTag xp = new CompoundTag();
        CompoundTag leg = new CompoundTag();
        for (Skill s : Skill.values()) {
            if (p.xp(s) > 0) xp.putLong(s.id(), p.xp(s));
            if (p.legendary(s) > 0) leg.putInt(s.id(), p.legendary(s));
        }
        t.put("xp", xp);
        t.put("legendary", leg);
        t.putDouble("character_xp", p.characterXp());
        CompoundTag attrs = new CompoundTag();
        for (Attribute a : Attribute.values()) if (p.attribute(a) > 0) attrs.putInt(a.id(), p.attribute(a));
        t.put("attributes", attrs);
        CompoundTag perks = new CompoundTag();
        p.perkRanks().forEach(perks::putInt);
        t.put("perks", perks);
        ListTag firsts = new ListTag();
        for (String f : p.firsts()) firsts.add(StringTag.valueOf(f));
        t.put("firsts", firsts);
        ListTag boosts = new ListTag();
        for (Map.Entry<Skill, SkillRules.Boost> e : p.boosts().entrySet()) {
            CompoundTag b = new CompoundTag();
            b.putString("skill", e.getKey().id());
            b.putInt("amount", e.getValue().amount());
            b.putString("source", e.getValue().source().name());
            b.putLong("until", e.getValue().untilTick());
            boosts.add(b);
        }
        t.put("boosts", boosts);
        if (p.background() != null) t.putString("background", p.background());
        t.putBoolean("flaw_off", p.flawBoughtOff());
        return t;
    }

    public static Progress read(CompoundTag t) {
        Progress p = new Progress();
        CompoundTag xp = t.getCompound("xp");
        CompoundTag leg = t.getCompound("legendary");
        for (Skill s : Skill.values()) {
            if (xp.contains(s.id())) p.restoreXp(s, xp.getLong(s.id()));
            if (leg.contains(s.id())) p.restoreLegendary(s, leg.getInt(s.id()));
        }
        p.restoreCharacterXp(t.getDouble("character_xp"));
        CompoundTag attrs = t.getCompound("attributes");
        for (Attribute a : Attribute.values()) if (attrs.contains(a.id())) p.restoreAttribute(a, attrs.getInt(a.id()));
        CompoundTag perks = t.getCompound("perks");
        for (String k : perks.getAllKeys()) p.restoreRanks(k, perks.getInt(k));
        ListTag firsts = t.getList("firsts", Tag.TAG_STRING);
        for (int i = 0; i < firsts.size(); i++) p.restoreFirst(firsts.getString(i));
        ListTag boosts = t.getList("boosts", Tag.TAG_COMPOUND);
        for (int i = 0; i < boosts.size(); i++) {
            CompoundTag b = boosts.getCompound(i);
            try {
                Skill s = Skill.byId(b.getString("skill")).orElseThrow();
                p.restoreBoost(new SkillRules.Boost(s, b.getInt("amount"),
                        SkillRules.BoostSource.valueOf(b.getString("source")), b.getLong("until")));
            } catch (RuntimeException ignored) {
                // a boost that no longer fits the rules is dropped
            }
        }
        p.restoreBackground(t.contains("background") ? t.getString("background") : null, t.getBoolean("flaw_off"));
        return p;
    }

    /** First-slice saves kept bare skill XP; character XP is rebuilt from the levels they reached. */
    public static Progress fromLegacyXp(CompoundTag xp) {
        Progress p = new Progress();
        for (Skill s : Skill.values()) if (xp.contains(s.id())) p.addXp(s, xp.getLong(s.id()));
        return p;
    }
}
