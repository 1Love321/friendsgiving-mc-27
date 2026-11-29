package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Stockpiles;
import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Stockpile sizes by Construction level, from {@code data/<ns>/exile/stockpiles/*.json}:
 * <pre>{ "sizes": [ { "construction": 0, "max_side": 5, "max_height": 2 } ] }</pre>
 * Rows from every file are merged; with none, exile-rules {@link Stockpiles#DEFAULT_SIZES} applies.
 */
public final class StockpileSizeTable extends SimpleJsonResourceReloadListener {
    public static final StockpileSizeTable INSTANCE = new StockpileSizeTable();

    private volatile List<Stockpiles.Size> sizes = Stockpiles.DEFAULT_SIZES;

    private StockpileSizeTable() { super(new Gson(), "exile/stockpiles"); }

    public Stockpiles.Size sizeFor(int constructionLevel) { return Stockpiles.sizeFor(sizes, constructionLevel); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        List<Stockpiles.Size> out = new ArrayList<>();
        files.forEach((file, json) -> {
            try {
                for (JsonElement e : GsonHelper.getAsJsonArray(json.getAsJsonObject(), "sizes")) {
                    JsonObject o = e.getAsJsonObject();
                    out.add(new Stockpiles.Size(GsonHelper.getAsInt(o, "construction", 0),
                            GsonHelper.getAsInt(o, "max_side"), GsonHelper.getAsInt(o, "max_height")));
                }
            } catch (RuntimeException ex) {
                ExileCore.LOGGER.error("Bad stockpile size file {}: {}", file, ex.getMessage());
            }
        });
        sizes = out.isEmpty() ? Stockpiles.DEFAULT_SIZES : List.copyOf(out);
        ExileCore.LOGGER.info("Exile Core: {} stockpile size rows", sizes.size());
    }
}
