package com.cybersicilian.exile_core.skills;

import com.cybersicilian.exile.rules.Attribute;
import com.cybersicilian.exile.rules.Progress;
import com.cybersicilian.exile.rules.Skill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Saves and loads a player's {@link Progress}. Perks are saved as {@code perks: {id: 1}} (older saves held ranks;
 * any rank counts as taken), feats as a string list, the draft as {@code drafts_done}, {@code draft_credit}, the
 * {@code offer} on the table and the {@code seen} cards. A save from before the draft (no {@code drafts_done}) has
 * its spent points turned into offers ({@link Progress#restoreDraftsFromPoints}). The old {@code boosts} tag is
 * ignored on load.
 */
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
        for (String id : p.perks()) perks.putInt(id, 1);
        t.put("perks", perks);
        ListTag feats = new ListTag();
        for (String f : p.feats()) feats.add(StringTag.valueOf(f));
        t.put("feats", feats);
        ListTag firsts = new ListTag();
        for (String f : p.firsts()) firsts.add(StringTag.valueOf(f));
        t.put("firsts", firsts);
        if (p.background() != null) t.putString("background", p.background());
        t.putBoolean("flaw_off", p.flawBoughtOff());
        t.putInt("drafts_done", p.draftsDone());
        t.putInt("draft_credit", p.draftCredit());
        t.put("offer", strings(p.offer()));
        t.put("seen", strings(p.seen()));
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
        for (String k : perks.getAllKeys()) if (perks.getInt(k) > 0 && stillANode(k)) p.restorePerk(k);
        ListTag feats = t.getList("feats", Tag.TAG_STRING);
        for (int i = 0; i < feats.size(); i++) p.restoreFeat(feats.getString(i));
        ListTag firsts = t.getList("firsts", Tag.TAG_STRING);
        for (int i = 0; i < firsts.size(); i++) p.restoreFirst(firsts.getString(i));
        p.restoreBackground(t.contains("background") ? t.getString("background") : null, t.getBoolean("flaw_off"));
        if (t.contains("drafts_done")) {
            p.restoreDrafts(t.getInt("drafts_done"), t.getInt("draft_credit"));
            ListTag seen = t.getList("seen", Tag.TAG_STRING);
            for (int i = 0; i < seen.size(); i++) p.restoreSeen(seen.getString(i));
            ListTag offer = t.getList("offer", Tag.TAG_STRING);
            java.util.List<String> keys = new java.util.ArrayList<>();
            for (int i = 0; i < offer.size(); i++) keys.add(offer.getString(i));
            p.restoreOffer(keys);
        } else {
            p.restoreDraftsFromPoints();
        }
        return p;
    }

    private static ListTag strings(java.util.Collection<String> values) {
        ListTag out = new ListTag();
        for (String v : values) out.add(StringTag.valueOf(v));
        return out;
    }

    /**
     * Whether a saved perk id is still a node, so a perk renamed by a table change refunds its point. While the
     * skill's table entry is not loaded the id is kept, so a failed table load never wipes perks.
     */
    private static boolean stillANode(String id) {
        int dot = id.indexOf('.');
        Skill s = dot < 0 ? null : Skill.byId(id.substring(0, dot)).orElse(null);
        if (s == null) return false;
        if (SkillTable.def(s).isEmpty()) return true;
        return SkillTable.node(id).isPresent();
    }

    /** First-slice saves kept bare skill XP; character XP is rebuilt from the levels they reached. */
    public static Progress fromLegacyXp(CompoundTag xp) {
        Progress p = new Progress();
        for (Skill s : Skill.values()) if (xp.contains(s.id())) p.addXp(s, xp.getLong(s.id()));
        return p;
    }
}
