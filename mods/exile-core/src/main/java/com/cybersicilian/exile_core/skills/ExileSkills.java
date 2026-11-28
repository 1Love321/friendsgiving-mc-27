package com.cybersicilian.exile_core.skills;

import com.cybersicilian.exile.rules.Progress;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile_core.data.ExileXp;
import net.minecraft.server.level.ServerPlayer;

/**
 * The skills API every system and mod reads: levels, flat bonuses, perks. Writing XP goes only through
 * {@link ExileXp#award}; this class never awards.
 */
public final class ExileSkills {
    private ExileSkills() {}

    public static Progress progress(ServerPlayer p) { return ExileXp.of(p).progress(); }

    public static int level(ServerPlayer p, Skill s) { return progress(p).level(s); }

    /** With an active dish or flask boost. Never use it for grid rings, perks or character XP. */
    public static int effectiveLevel(ServerPlayer p, Skill s) { return progress(p).effectiveLevel(s, p.level().getGameTime()); }

    /**
     * A flat bonus, e.g. {@code bonus(p, "mining.dig_speed")} is 0.5 at Mining 99 (+50%), more with root ranks.
     * Stats are listed in each skill's table file.
     */
    public static double bonus(ServerPlayer p, String stat) {
        int dot = stat.indexOf('.');
        Skill s = dot < 0 ? null : Skill.byId(stat.substring(0, dot)).orElse(null);
        if (s == null) return 0;
        return SkillTable.at99(stat) * progress(p).flatBonusScale(s);
    }

    /** Whether the player holds at least one rank of a perk node, e.g. "mining.keen_eye". */
    public static boolean has(ServerPlayer p, String nodeId) { return progress(p).has(nodeId); }

    public static int ringCap(ServerPlayer p, Skill s) { return progress(p).ringCap(s); }
}
