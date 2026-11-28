package com.cybersicilian.exile_frontier.foundry;

import com.cybersicilian.exile_frontier.ExileFrontier;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Foundry stone is the Sunken Foundry's wall, in the spirit of Terraria's dungeon brick. It shrugs off
 * explosions, the Wither and pistons, no vanilla mob spawns on it, and without a strong enough tool it takes
 * the best part of an hour to chip out one block. So the labyrinth has to be walked, not dug.
 *
 * <p>A tool is strong enough when it's in {@code #exile_frontier:foundry_breakers} or a registered breaker test
 * accepts it. Exile Tinkers registers the test for its post-Foundry head materials, since every Tinkers tool
 * shares one item id and a tag can't tell their materials apart.
 */
public final class FoundryStone {
    /** Every Foundry stone block. */
    public static final TagKey<Block> BLOCKS = TagKey.create(Registries.BLOCK, ExileFrontier.id("foundry_stone"));
    /** Tools that cut Foundry stone at the normal rate. */
    public static final TagKey<Item> BREAKERS = TagKey.create(Registries.ITEM, ExileFrontier.id("foundry_breakers"));
    /** Without a breaker, mining runs at this fraction of normal: about an hour a block with a good pickaxe. */
    static final float UNFIT_FACTOR = 0.003F;

    private static final List<Predicate<ItemStack>> BREAKER_TESTS = new CopyOnWriteArrayList<>();

    private FoundryStone() {
    }

    /** Lets another mod say which of its tools can cut Foundry stone (for example, by head material). */
    public static void registerBreaker(Predicate<ItemStack> test) {
        BREAKER_TESTS.add(test);
    }

    public static boolean isBreaker(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(BREAKERS)) {
            return true;
        }
        for (Predicate<ItemStack> test : BREAKER_TESTS) {
            if (test.test(stack)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getState().is(BLOCKS) && !isBreaker(event.getEntity().getMainHandItem())) {
            event.setNewSpeed(event.getNewSpeed() * UNFIT_FACTOR);
        }
    }
}
