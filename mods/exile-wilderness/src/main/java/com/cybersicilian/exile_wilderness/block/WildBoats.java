package com.cybersicilian.exile_wilderness.block;

import java.util.function.Supplier;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/**
 * The redwood boat type, added to Boat.Type by META-INF/enumextensions.json. The vanilla boat and chest boat
 * entities, renderers and model layers then cover it; its textures are textures/entity/(chest_)boat/redwood.png.
 */
public final class WildBoats {
    public static final EnumProxy<Boat.Type> REDWOOD = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> WildBlocks.REDWOOD_PLANKS.get(),
            "exile_wilderness:redwood",
            (Supplier<Item>) () -> WildBlocks.REDWOOD_BOAT.get(),
            (Supplier<Item>) () -> WildBlocks.REDWOOD_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK,
            false);

    private WildBoats() {
    }
}
