package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * XP for acts that aren't breaking a block or running a machine (#99): a cast, an inscription, a summoning, from
 * {@code data/<ns>/exile/act_xp/*.json}:
 * <pre>{ "irons_spellbooks:cast": { "skill": "channeling", "xp": 2, "per_level": 1 },
 *   "irons_spellbooks:summon_vex": { "skill": "summoning", "xp": 3, "per_level": 1 } }</pre>
 * A mod's hook names its act and, when it has one, the act's subject (a spell id): the subject's own row wins over the
 * act's, so a summon spell trains Summoning instead of Channeling. Each act trains exactly one skill, through
 * {@link ExileXp#award} (fake players train nothing there). An act with no row trains nothing.
 */
public final class ActXpTable extends SimpleJsonResourceReloadListener {
    public static final ActXpTable INSTANCE = new ActXpTable();

    public record Act(Skill skill, double xp, double perLevel) {
        public double at(int level) { return xp + perLevel * Math.max(0, level); }
    }

    private volatile Map<ResourceLocation, Act> acts = Map.of();

    private ActXpTable() { super(new Gson(), "exile/act_xp"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        Map<ResourceLocation, Act> out = new HashMap<>();
        files.forEach((file, json) -> {
            try {
                for (Map.Entry<String, JsonElement> e : json.getAsJsonObject().entrySet()) {
                    if (e.getKey().startsWith("_")) continue;
                    JsonObject o = e.getValue().getAsJsonObject();
                    Skill skill = Skill.valueOf(o.get("skill").getAsString().toUpperCase(Locale.ROOT));
                    out.put(ResourceLocation.parse(e.getKey()), new Act(skill, JsonTables.num(o, "xp", 0), JsonTables.num(o, "per_level", 0)));
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad act XP file {}: {}", file, ex.getMessage());
            }
        });
        acts = Map.copyOf(out);
    }

    /** The row for this act and subject: the subject's own, else the act's, else null. */
    @Nullable
    public static Act of(ResourceLocation act, @Nullable ResourceLocation subject) {
        Act a = subject == null ? null : INSTANCE.acts.get(subject);
        return a != null ? a : INSTANCE.acts.get(act);
    }

    /** Pays one act at {@code level} (a spell's level, 0 when it has none); returns the XP given. */
    public static long award(ServerPlayer player, ResourceLocation act, @Nullable ResourceLocation subject, int level) {
        Act a = of(act, subject);
        return a == null || a.at(level) <= 0 ? 0 : ExileXp.award(player, a.skill(), a.at(level));
    }
}
