package com.cybersicilian.exile_core.building;

import net.minecraft.util.StringRepresentable;

/**
 * How far a ramp piece rises across its one block of run, in sixteenths: a steep ramp climbs a whole block, and a
 * gentle ramp is two pieces (low then high) that climb it over two blocks.
 */
public enum RampSlope implements StringRepresentable {
    STEEP("steep", 0, 16),
    LOW("low", 0, 8),
    HIGH("high", 8, 16);

    private final String name;
    /** Height of the downhill edge, in sixteenths of a block. */
    public final int low;
    /** Height of the uphill edge, in sixteenths of a block. */
    public final int high;

    RampSlope(String name, int low, int high) {
        this.name = name;
        this.low = low;
        this.high = high;
    }

    /** The rise across the piece, in sixteenths: also the number of collision steps. */
    public int rise() {
        return high - low;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
