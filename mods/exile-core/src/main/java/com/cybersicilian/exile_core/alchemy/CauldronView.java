package com.cybersicilian.exile_core.alchemy;

import net.minecraft.nbt.CompoundTag;

/**
 * What the client draws on the cauldron's liquid (Alchemy tab, the map; no screen): the map's radii and how far the
 * fog has cleared, the marker, the queued path (from Alchemy 10), the visible nodes and curdle patches, and the far
 * regions whose reagents the steersman has used. Coordinates are map units; arrays are flattened, in hundredths.
 *
 * @param nodes   x, y, catch radius, kind ordinal, state (0 open, 1 brewed, 2 heating) per node
 * @param curdles x, y, radius per patch
 * @param far     from and to bearings per visible far region
 */
public record CauldronView(boolean liquid, String base, float inner, float outer, float clear, float markerX,
                           float markerY, boolean sludge, boolean bottling, int heat, int pumps, int[] path,
                           int[] nodes, int[] curdles, int[] far, int effects) {
    public static final CauldronView EMPTY = new CauldronView(false, "", 1, 1, 0, 0, 0, false, false, 0, 3,
            new int[0], new int[0], new int[0], new int[0], 0);

    static CauldronView read(CompoundTag v) {
        if (!v.contains("base")) return EMPTY;
        return new CauldronView(true, v.getString("base"), v.getFloat("inner"), Math.max(0.1f, v.getFloat("outer")),
                v.getFloat("clear"), v.getFloat("mx"), v.getFloat("my"), v.getBoolean("sludge"), v.getBoolean("bottling"),
                v.getInt("heat"), v.getInt("pumps"), v.getIntArray("path"), v.getIntArray("nodes"),
                v.getIntArray("curdles"), v.getIntArray("far"), v.getInt("effects"));
    }
}
