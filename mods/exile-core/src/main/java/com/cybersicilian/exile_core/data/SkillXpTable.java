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

/**
 * XP and calorie cost for breaking blocks, from {@code data/<ns>/exile/skill_xp/*.json}:
 * <pre>{ "skill": "mining", "entries": { "minecraft:stone": { "xp": 1, "calories": 2 }, "#minecraft:logs": { "skill": "construction", "xp": 4 } } }</pre>
 * A block id wins over a tag. Blocks with no entry give no XP and cost the base work calories.
 */
public final class SkillXpTable extends SimpleJsonResourceReloadListener {
    public static final SkillXpTable INSTANCE = new SkillXpTable();
    public static final double BASE_WORK_CALORIES = 1.0;

    public record Award(Skill skill, double xp, double calories) {}

    private final Map<ResourceLocation, Award> byBlock = new HashMap<>();
    private final List<Map.Entry<TagKey<Block>, Award>> byTag = new ArrayList<>();

    private SkillXpTable() { super(new Gson(), "exile/skill_xp"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        byBlock.clear();
        byTag.clear();
        files.forEach((file, json) -> {
            try {
                JsonObject root = json.getAsJsonObject();
                String fileSkill = root.has("skill") ? root.get("skill").getAsString() : "mining";
                for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("entries").entrySet()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    Skill skill = Skill.valueOf((o.has("skill") ? o.get("skill").getAsString() : fileSkill).toUpperCase(Locale.ROOT));
                    Award a = new Award(skill, JsonTables.num(o, "xp", 0), JsonTables.num(o, "calories", BASE_WORK_CALORIES));
                    if (JsonTables.isTag(e.getKey())) {
                        byTag.add(Map.entry(TagKey.create(Registries.BLOCK, ResourceLocation.parse(e.getKey().substring(1))), a));
                    } else {
                        byBlock.put(ResourceLocation.parse(e.getKey()), a);
                    }
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad skill XP file {}: {}", file, ex.getMessage());
            }
        });
        ExileCore.LOGGER.info("Exile Core: {} block and {} tag XP entries", byBlock.size(), byTag.size());
    }

    /** The award for breaking this block, or null. */
    public Award forBlock(BlockState state) {
        Award a = byBlock.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (a != null) return a;
        for (Map.Entry<TagKey<Block>, Award> t : byTag) if (state.is(t.getKey())) return t.getValue();
        return null;
    }
}
