package com.cybersicilian.exile_core.data;

import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;

/** Small helpers shared by the data table loaders. */
final class JsonTables {
    private JsonTables() {}

    static double num(JsonObject o, String key, double fallback) {
        return o.has(key) ? GsonHelper.getAsDouble(o, key) : fallback;
    }

    /** A key is a registry id ("minecraft:stone") or a tag ("#minecraft:logs"). */
    static boolean isTag(String key) { return key.startsWith("#"); }
}
