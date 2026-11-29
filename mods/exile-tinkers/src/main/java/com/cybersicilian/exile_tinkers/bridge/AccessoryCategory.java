package com.cybersicilian.exile_tinkers.bridge;

import com.cybersicilian.exile_tinkers.ExileTinkers;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * An Apotheosis loot category for accessories (Curios items), so they can roll affixes and take gems like gear.
 * Membership is the item tag {@code #exile_tinkers:accessories}, so any mod's accessory joins by data. Affixes
 * that fit it list {@code exile_tinkers:accessory} in their categories (see data/exile_tinkers/affixes).
 * The slot group is "any": the attribute applies wherever the item is equipped, which for an accessory is its
 * Curios slot. A Curios-only slot group is a follow-up.
 */
public final class AccessoryCategory {
    public static final ResourceLocation ID = ExileTinkers.id("accessory");
    public static final TagKey<Item> ACCESSORIES = TagKey.create(Registries.ITEM, ExileTinkers.id("accessories"));
    /** Checked before Apotheosis' own categories (which sit at 1000). */
    private static final int PRIORITY = 500;

    private AccessoryCategory() {
    }

    public static void register(RegisterEvent event) {
        event.register(Apoth.BuiltInRegs.LOOT_CATEGORY.key(), ID,
                () -> new LootCategory(stack -> stack.is(ACCESSORIES), ALObjects.EquipmentSlotGroups.ANY, PRIORITY));
    }
}
