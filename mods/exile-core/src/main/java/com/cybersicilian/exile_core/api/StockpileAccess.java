package com.cybersicilian.exile_core.api;

import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The one way any mod reads or moves what is stored (design bible: Storage). Exile Core owns stockpiles; crafting
 * from nearby storage, town economies (Exile Commons, which maps a settlement to its bounds) and logistics all go
 * through this. Areas are boxes from {@code min} to {@code max}, inclusive. The live instance is
 * {@link ExileServices#stockpiles()}; the implementation lands with world systems (#16).
 */
public interface StockpileAccess {
    /** Everything stored in the box, by item id. */
    Map<ResourceLocation, Long> contents(Level level, BlockPos min, BlockPos max);

    /** Takes up to {@code amount} matching items from the box; returns what was taken. */
    ItemStack take(Level level, BlockPos min, BlockPos max, Predicate<ItemStack> filter, int amount, boolean simulate);

    /** Stores a stack in the box; returns the remainder that did not fit. */
    ItemStack put(Level level, BlockPos min, BlockPos max, ItemStack stack, boolean simulate);

    /** Until stockpiles ship: nothing stored, nothing moves. */
    StockpileAccess NONE = new StockpileAccess() {
        public Map<ResourceLocation, Long> contents(Level l, BlockPos a, BlockPos b) { return Map.of(); }

        public ItemStack take(Level l, BlockPos a, BlockPos b, Predicate<ItemStack> f, int n, boolean sim) { return ItemStack.EMPTY; }

        public ItemStack put(Level l, BlockPos a, BlockPos b, ItemStack s, boolean sim) { return s; }
    };
}
