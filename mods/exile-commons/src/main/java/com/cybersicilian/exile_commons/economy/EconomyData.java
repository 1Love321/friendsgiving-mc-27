package com.cybersicilian.exile_commons.economy;

import com.cybersicilian.exile_commons.ExileCommons;
import com.cybersicilian.exile_commons.room.RoomType;
import com.cybersicilian.exile_commons.town.Profession;
import com.cybersicilian.exile_commons.world.DailyTick;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Datapack tables in data/<namespace>/exile/economy/*.json. Later files replace rows by id. */
public final class EconomyData extends SimpleJsonResourceReloadListener {
    public static final EconomyData INSTANCE = new EconomyData();
    private static Map<String, TagKey<Item>> tags = Map.of();

    private EconomyData() { super(new Gson(), "exile/economy"); }

    @Override protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        CommodityRegistry goods = new CommodityRegistry();
        Map<String, Profession> jobs = new LinkedHashMap<>();
        Map<String, TagKey<Item>> itemTags = new LinkedHashMap<>();
        files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(file -> {
            try {
                JsonObject root = file.getValue().getAsJsonObject();
                if (root.has("commodities")) for (var entry : root.getAsJsonObject("commodities").entrySet()) {
                    JsonObject row = entry.getValue().getAsJsonObject();
                    String id = entry.getKey();
                    Commodity c = new Commodity(id, row.get("base_value").getAsLong(), row.get("daily_use").getAsDouble(),
                            row.get("food").getAsBoolean(), Tier.valueOf(row.get("min_tier").getAsString().toUpperCase(Locale.ROOT)));
                    TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(row.get("tag").getAsString()));
                    if (c.dailyUse() < 0 || !Double.isFinite(c.dailyUse())) throw new IllegalArgumentException("invalid daily_use " + id);
                    goods.add(c);
                    itemTags.put(id, tag);
                }
                if (root.has("professions")) for (var entry : root.getAsJsonObject("professions").entrySet()) {
                    JsonObject row = entry.getValue().getAsJsonObject();
                    RoomType room = RoomType.byId(row.get("work_room").getAsString());
                    if (room == null || room == RoomType.UNKNOWN) throw new IllegalArgumentException("invalid room " + entry.getKey());
                    Map<String, Double> inputs = new LinkedHashMap<>();
                    row.getAsJsonObject("inputs").entrySet().forEach(e -> inputs.put(e.getKey(), e.getValue().getAsDouble()));
                    double output = row.get("output").getAsDouble();
                    if (!Double.isFinite(output) || output <= 0 || inputs.values().stream().anyMatch(v -> !Double.isFinite(v) || v < 0))
                        throw new IllegalArgumentException("invalid output or inputs " + entry.getKey());
                    jobs.put(entry.getKey(), new Profession(entry.getKey(), room, row.get("product").getAsString(), output,
                            Map.copyOf(inputs), row.get("skill").getAsString()));
                }
            } catch (RuntimeException ex) {
                ExileCommons.LOG.error("Invalid economy file {}: {}", file.getKey(), ex.getMessage());
            }
        });
        jobs.entrySet().removeIf(e -> {
            Profession p = e.getValue();
            boolean invalid = goods.get(p.product()).isEmpty() || p.inputs().keySet().stream().anyMatch(id -> goods.get(id).isEmpty());
            if (invalid) ExileCommons.LOG.error("Profession {} references unknown commodities", e.getKey());
            return invalid;
        });
        DailyTick.goods = goods;
        DailyTick.professions = Map.copyOf(jobs);
        tags = Map.copyOf(itemTags);
    }

    public static Optional<Commodity> commodityFor(ItemStack stack) {
        return tags.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .filter(e -> stack.is(e.getValue())).map(e -> DailyTick.goods.get(e.getKey()).orElse(null))
                .filter(java.util.Objects::nonNull).findFirst();
    }
}
