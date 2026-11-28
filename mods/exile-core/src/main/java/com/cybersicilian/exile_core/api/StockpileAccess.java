package com.cybersicilian.exile_core.api;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Exile Core owns stockpiles (design bible: Storage): placeable blocks live in stockpiles, chests hold the rest.
 * Crafting from nearby storage, town workers and Create logistics all go through this, never through a chest's
 * inventory directly. The implementation lands with world systems (#16).
 */
public interface StockpileAccess {
    /** How many items matching {@code filter} are reachable from {@code origin} within {@code radius}. */
    long count(Level level, BlockPos origin, int radius, Predicate<ItemStack> filter);

    /** Takes up to {@code amount}; returns what was taken (empty when none). Simulate first with {@code simulate}. */
    ItemStack take(Level level, BlockPos origin, int radius, Predicate<ItemStack> filter, int amount, boolean simulate);

    /** Stores a stack; returns the remainder that did not fit. */
    ItemStack put(Level level, BlockPos origin, int radius, ItemStack stack, boolean simulate);
}
