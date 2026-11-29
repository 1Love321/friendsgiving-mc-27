package com.cybersicilian.exile_core.congruency;

import com.cybersicilian.exile.rules.congruency.CongruencyAudit;
import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Families and documented exceptions for the congruency audit, from {@code data/<ns>/exile/congruency/*.json}:
 * <pre>{ "families": { "logs": "#minecraft:logs" },
 *   "exceptions": [ { "family": "logs", "member": "minecraft:crimson_stem", "trait": "fuel", "reason": "..." } ] }</pre>
 * Any mod or data pack adds families and exceptions with its own file; an exception without a reason is rejected.
 */
public final class CongruencyTable extends SimpleJsonResourceReloadListener {
    public static final CongruencyTable INSTANCE = new CongruencyTable();

    private final Map<String, ResourceLocation> families = new LinkedHashMap<>();
    private final List<CongruencyAudit.Exception> exceptions = new ArrayList<>();
    private double threshold = CongruencyAudit.DEFAULT_THRESHOLD;

    private CongruencyTable() { super(new Gson(), "exile/congruency"); }

    public Map<String, ResourceLocation> families() { return families; }

    public List<CongruencyAudit.Exception> exceptions() { return exceptions; }

    public double threshold() { return threshold; }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        families.clear();
        exceptions.clear();
        threshold = CongruencyAudit.DEFAULT_THRESHOLD;
        files.forEach((file, json) -> {
            try {
                JsonObject root = json.getAsJsonObject();
                if (root.has("threshold")) threshold = root.get("threshold").getAsDouble();
                if (root.has("families")) {
                    for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("families").entrySet()) {
                        String tag = e.getValue().getAsString();
                        if (!tag.startsWith("#")) throw new IllegalArgumentException("family " + e.getKey() + " must be an item tag");
                        families.put(e.getKey(), ResourceLocation.parse(tag.substring(1)));
                    }
                }
                if (root.has("exceptions")) {
                    for (JsonElement e : root.getAsJsonArray("exceptions")) {
                        JsonObject o = e.getAsJsonObject();
                        exceptions.add(new CongruencyAudit.Exception(str(o, "family", "*"), o.get("member").getAsString(),
                                str(o, "trait", "*"), str(o, "reason", "")));
                    }
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad congruency file {}: {}", file, ex.getMessage());
            }
        });
    }

    private static String str(JsonObject o, String k, String d) { return o.has(k) ? o.get(k).getAsString() : d; }
}
