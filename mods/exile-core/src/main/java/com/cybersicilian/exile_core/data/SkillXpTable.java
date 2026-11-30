package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * XP and calorie cost for breaking blocks, from {@code data/<ns>/exile/skill_xp/*.json}:
 * <pre>{ "skill": "mining", "entries": { "minecraft:stone": { "xp": 1, "calories": 2 }, "#minecraft:logs": { "skill": "logging", "xp": 4 } } }</pre>
 * A block id wins over a tag, and a tag wins over a {@code "fallback": true} tag (such as {@code #c:ores}, for ores no
 * file names), whatever order the files load in. A block with an {@code age} property (crops, colonies) pays only when
 * fully grown, so planting and breaking a seedling trains nothing. Blocks with no entry give no XP and cost the base
 * work calories. Roster mods' entries live in one file per mod beside {@code vanilla.json} (docs/wiring.md).
 *
 * <p>An entry with a {@code "use"} object pays for picking, not breaking: a right-click that changes a block standing in
 * that state (every named property at the named value) pays the award, and breaking it pays nothing. Fruit on Fruits
 * Delight's leaves: {@code "fruitsdelight:peach_leaves": { "xp": 2, "use": { "type": "fruits", "persistent": "false" } }}
 * ({@link com.cybersicilian.exile_core.event.WorkEvents#onUse}).
 */
public final class SkillXpTable extends SimpleJsonResourceReloadListener {
    public static final SkillXpTable INSTANCE = new SkillXpTable();
    public static final double BASE_WORK_CALORIES = 1.0;

    public record Award(Skill skill, double xp, double calories) {}

    /** A picking award: paid when a right-click changes a block standing in {@code state} (property name to value). */
    public record Use(Map<String, String> state, Award award) {
        public boolean matches(BlockState s) {
            for (Map.Entry<String, String> e : state.entrySet()) {
                Property<?> p = s.getBlock().getStateDefinition().getProperty(e.getKey());
                if (p == null || !e.getValue().equals(valueName(s, p))) return false;
            }
            return true;
        }
    }

    private final Map<ResourceLocation, Award> byBlock = new HashMap<>();
    private final List<Map.Entry<TagKey<Block>, Award>> byTag = new ArrayList<>();
    private final List<Map.Entry<TagKey<Block>, Award>> fallbackTags = new ArrayList<>();
    private final Map<ResourceLocation, List<Use>> byUse = new HashMap<>();

    private SkillXpTable() { super(new Gson(), "exile/skill_xp"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        byBlock.clear();
        byTag.clear();
        fallbackTags.clear();
        byUse.clear();
        files.forEach((file, json) -> {
            try {
                JsonObject root = json.getAsJsonObject();
                String fileSkill = root.has("skill") ? root.get("skill").getAsString() : "mining";
                for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("entries").entrySet()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    Skill skill = Skill.valueOf((o.has("skill") ? o.get("skill").getAsString() : fileSkill).toUpperCase(Locale.ROOT));
                    Award a = new Award(skill, JsonTables.num(o, "xp", 0), JsonTables.num(o, "calories", BASE_WORK_CALORIES));
                    if (o.has("use")) {   // a picking award, by block id only
                        Map<String, String> state = new HashMap<>();
                        o.getAsJsonObject("use").entrySet().forEach(u -> state.put(u.getKey(), u.getValue().getAsString()));
                        byUse.computeIfAbsent(ResourceLocation.parse(e.getKey()), k -> new ArrayList<>()).add(new Use(Map.copyOf(state), a));
                    } else if (JsonTables.isTag(e.getKey())) {
                        boolean fallback = o.has("fallback") && o.get("fallback").getAsBoolean();
                        (fallback ? fallbackTags : byTag).add(
                                Map.entry(TagKey.create(Registries.BLOCK, ResourceLocation.parse(e.getKey().substring(1))), a));
                    } else {
                        byBlock.put(ResourceLocation.parse(e.getKey()), a);
                    }
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad skill XP file {}: {}", file, ex.getMessage());
            }
        });
        ExileCore.LOGGER.info("Exile Core: {} block, {} tag, {} fallback tag and {} picking XP entries", byBlock.size(),
                byTag.size(), fallbackTags.size(), byUse.size());
    }

    /** The award for breaking this block, or null. */
    public Award forBlock(BlockState state) {
        return fullyGrown(state) ? forHarvest(state) : null;
    }

    /** The award for harvesting this block in place (a berry bush picked at any ripe stage), or null. */
    public Award forHarvest(BlockState state) {
        Award a = byBlock.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (a != null) return a;
        for (Map.Entry<TagKey<Block>, Award> t : byTag) if (state.is(t.getKey())) return t.getValue();
        for (Map.Entry<TagKey<Block>, Award> t : fallbackTags) if (state.is(t.getKey())) return t.getValue();
        return null;
    }

    /** The picking award for right-clicking a block in this state, or null. */
    public Use forUse(BlockState state) {
        List<Use> uses = byUse.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (uses == null) return null;
        for (Use u : uses) if (u.matches(state)) return u;
        return null;
    }

    /** A property's value as its serialized name ({@code "fruits"}, {@code "4"}, {@code "false"}). */
    static <T extends Comparable<T>> String valueName(BlockState state, Property<T> p) {
        return p.getName(state.getValue(p));
    }

    /** False for a block whose {@code age} property is below its maximum (an unripe crop); true for everything else. */
    public static boolean fullyGrown(BlockState state) {
        for (Property<?> p : state.getProperties()) {
            if (p instanceof IntegerProperty age && "age".equals(age.getName())) {
                int max = age.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(0);
                return state.getValue(age) >= max;
            }
        }
        return true;
    }
}
