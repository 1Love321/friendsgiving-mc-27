package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile.rules.Food;
import com.cybersicilian.exile.rules.Nutrients;
import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/**
 * Food profiles (design bible: Calories and cuisine), from {@code data/<ns>/exile/foods/*.json}:
 * <pre>{ "minecraft:bread": { "calories": 600, "carbs": 9, "protein": 3, "fat": 1, "vitamins": 2, "spoil_days": 5 } }</pre>
 * A food with no entry falls back to its vanilla nutrition x {@link #FALLBACK_CALORIES_PER_POINT}, all carbs,
 * so an unlisted mod food still feeds you but never balances a diet.
 */
public final class FoodTable extends SimpleJsonResourceReloadListener {
    public static final FoodTable INSTANCE = new FoodTable();
    public static final int FALLBACK_CALORIES_PER_POINT = 120;

    private final Map<ResourceLocation, Food> foods = new HashMap<>();

    private FoodTable() { super(new Gson(), "exile/foods"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        foods.clear();
        files.forEach((file, json) -> {
            try {
                for (Map.Entry<String, JsonElement> e : json.getAsJsonObject().entrySet()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    Nutrients n = new Nutrients(JsonTables.num(o, "carbs", 0), JsonTables.num(o, "protein", 0),
                            JsonTables.num(o, "fat", 0), JsonTables.num(o, "vitamins", 0));
                    foods.put(ResourceLocation.parse(e.getKey()), new Food(e.getKey(),
                            (int) JsonTables.num(o, "calories", 0), n, JsonTables.num(o, "spoil_days", 0)));
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad food file {}: {}", file, ex.getMessage());
            }
        });
        ExileCore.LOGGER.info("Exile Core: {} foods", foods.size());
    }

    /** The food profile for an eaten stack, or null when it is not food. */
    public Food forStack(ItemStack stack, FoodProperties vanilla) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        Food f = foods.get(id);
        if (f != null) return f;
        if (vanilla == null) return null;
        int cal = vanilla.nutrition() * FALLBACK_CALORIES_PER_POINT;
        return new Food(id.toString(), cal, new Nutrients(vanilla.nutrition(), 0, 0, 0), 0);
    }
}
