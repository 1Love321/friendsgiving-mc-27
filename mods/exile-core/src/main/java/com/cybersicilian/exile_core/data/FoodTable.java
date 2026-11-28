package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile.rules.Cuisine;
import com.cybersicilian.exile.rules.Food;
import com.cybersicilian.exile.rules.FoodTier;
import com.cybersicilian.exile.rules.Nutrients;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.Spoilage;
import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The one food table (Design tab: Calories and cuisine; food tab: Dishes by tier, Preservation and storage), from
 * {@code data/<ns>/exile/foods/*.json}:
 * <pre>{ "minecraft:bread": { "calories": 500, "carbs": 16, "protein": 4, "fat": 1, "vitamins": 0,
 *   "tier": "cooked", "group": "bread", "poison": 0, "boost": { "skill": "mining", "amount": 2, "minutes": 10 } } }</pre>
 * {@code group} gives the food tab's shelf life; {@code fresh_days}/{@code rot_days} override it, and the old
 * {@code spoil_days} means rotten at that day. A food with no row falls back to its vanilla nutrition x
 * {@link #FALLBACK_CALORIES_PER_POINT}, all carbs, with its tier from the {@code exile_core:food/<tier>} item tags,
 * so an unlisted mod food still feeds you but never balances a diet.
 */
public final class FoodTable extends SimpleJsonResourceReloadListener {
    public static final FoodTable INSTANCE = new FoodTable();
    public static final int FALLBACK_CALORIES_PER_POINT = 120;

    /** A row: the food, its dish boost if any, and its Cooking XP if it overrides the tier default. */
    public record Entry(Food food, Cuisine.BoostSpec boost, Double xp) {}

    private final Map<ResourceLocation, Entry> foods = new HashMap<>();

    private FoodTable() { super(new Gson(), "exile/foods"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        foods.clear();
        files.forEach((file, json) -> {
            for (Map.Entry<String, JsonElement> e : json.getAsJsonObject().entrySet()) {
                try {
                    foods.put(ResourceLocation.parse(e.getKey()), parse(e.getKey(), e.getValue().getAsJsonObject()));
                } catch (RuntimeException ex) {
                    ExileCore.LOGGER.error("Bad food {} in {}: {}", e.getKey(), file, ex.getMessage());
                }
            }
        });
        ExileCore.LOGGER.info("Exile Core: {} foods", foods.size());
    }

    private static Entry parse(String id, JsonObject o) {
        Nutrients n = new Nutrients(JsonTables.num(o, "carbs", 0), JsonTables.num(o, "protein", 0),
                JsonTables.num(o, "fat", 0), JsonTables.num(o, "vitamins", 0));
        FoodTier tier = o.has("tier") ? FoodTier.byId(o.get("tier").getAsString())
                .orElseThrow(() -> new IllegalArgumentException("unknown tier")) : FoodTier.RAW;
        Spoilage.Shelf shelf = Spoilage.Shelf.NEVER;
        if (o.has("group")) {
            shelf = Spoilage.FoodGroup.byId(o.get("group").getAsString())
                    .orElseThrow(() -> new IllegalArgumentException("unknown group")).shelf();
        } else if (o.has("spoil_days")) {
            shelf = Spoilage.Shelf.ofRotDays(JsonTables.num(o, "spoil_days", 0));
        }
        if (o.has("fresh_days") || o.has("rot_days")) {
            shelf = new Spoilage.Shelf(JsonTables.num(o, "fresh_days", shelf.freshDays()),
                    JsonTables.num(o, "rot_days", shelf.rotDays()),
                    !o.has("rots") || o.get("rots").getAsBoolean());
        }
        Food food = new Food(id, (int) JsonTables.num(o, "calories", 0), n, shelf, tier, JsonTables.num(o, "poison", 0));
        Cuisine.BoostSpec boost = null;
        if (o.has("boost")) {
            JsonObject b = o.getAsJsonObject("boost");
            Skill skill = Skill.byId(b.get("skill").getAsString()).orElseThrow(() -> new IllegalArgumentException("unknown skill"));
            boost = new Cuisine.BoostSpec(skill, (int) JsonTables.num(b, "amount", 1), JsonTables.num(b, "minutes", 10));
        }
        Double xp = o.has("xp") ? JsonTables.num(o, "xp", 0) : null;
        return new Entry(food, boost, xp);
    }

    /** The row for an item, or null when the table has none. */
    public Entry entry(Item item) { return foods.get(BuiltInRegistries.ITEM.getKey(item)); }

    /** The food profile for an eaten stack, or null when it is not food. */
    public Food forStack(ItemStack stack, FoodProperties vanilla) {
        Entry e = entry(stack.getItem());
        if (e != null) return e.food();
        if (vanilla == null) return null;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        int cal = vanilla.nutrition() * FALLBACK_CALORIES_PER_POINT;
        return new Food(id.toString(), cal, new Nutrients(vanilla.nutrition(), 0, 0, 0), Spoilage.Shelf.NEVER, tagTier(stack));
    }

    /** A food's tier from the {@code exile_core:food/<tier>} item tags, for foods with no row; raw when untagged. */
    public static FoodTier tagTier(ItemStack stack) {
        for (FoodTier t : new FoodTier[] {FoodTier.COMPLEX, FoodTier.COOKED, FoodTier.CAMPFIRE}) {
            if (stack.is(TIER_TAGS.get(t))) return t;
        }
        return FoodTier.RAW;
    }

    private static final Map<FoodTier, TagKey<Item>> TIER_TAGS = new HashMap<>();

    static {
        for (FoodTier t : FoodTier.values()) {
            TIER_TAGS.put(t, TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "food/" + t.id())));
        }
    }
}
