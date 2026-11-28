package com.cybersicilian.exile_core.compat;

import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Engineering XP per machine block (Skills and perks tab: Engineering), from {@code data/<ns>/exile/machine_xp/*.json}:
 * <pre>{ "create:mechanical_press": { "build": 10, "first_run": 8 } }</pre>
 * {@code build} pays for placing the block, {@code first_run} (before the firsts multiplier) for the first run of
 * each recipe on it. Keys are block ids; a missing mod's ids are simply never matched.
 */
public final class MachineXpTable extends SimpleJsonResourceReloadListener {
    public static final MachineXpTable INSTANCE = new MachineXpTable();

    public record Machine(double build, double firstRun) {}

    private final Map<ResourceLocation, Machine> byBlock = new HashMap<>();

    private MachineXpTable() { super(new Gson(), "exile/machine_xp"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        byBlock.clear();
        files.forEach((file, json) -> {
            try {
                for (Map.Entry<String, JsonElement> e : json.getAsJsonObject().entrySet()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    byBlock.put(ResourceLocation.parse(e.getKey()), new Machine(
                            GsonHelper.getAsDouble(o, "build", 0), GsonHelper.getAsDouble(o, "first_run", 0)));
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad machine XP file {}: {}", file, ex.getMessage());
            }
        });
        ExileCore.LOGGER.info("Exile Core: {} machine XP entries", byBlock.size());
    }

    /** The row for this block id, or null. */
    public Machine get(ResourceLocation blockId) { return byBlock.get(blockId); }
}
