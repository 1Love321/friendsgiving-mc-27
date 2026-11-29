package com.cybersicilian.exile_tinkers.forge;

import com.cybersicilian.exile.rules.forging.ForgeQuality;
import com.cybersicilian.exile.rules.forging.Temper;
import com.cybersicilian.exile_tinkers.ExileTinkers;
import com.cybersicilian.exile_tinkers.modifier.TinkersModifiers;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * Carries forging onto the tool: when the Tinker Station builds a tool, the forged parts in its slots give the tool
 * a quality modifier ({@code exile_tinkers:quality_<grade>}, the weakest forged part's grade; Plain adds none) and a
 * temper modifier ({@code exile_tinkers:temper_<colour>}, the first forged steel part's). The modifiers are data
 * ({@code tinkering/modifiers/}): stat multipliers, and extra modifier slots for the better grades, which is how
 * quality reaches the Apotheosis bridge's slots. A Masterwork also gets a socket.
 *
 * <p>The station fires {@code ItemCraftedEvent} with its own inventory before it uses up the parts, so the parts are
 * still there to read.
 */
public final class ForgedTools {
    private ForgedTools() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack result = event.getCrafting();
        if (!(result.getItem() instanceof IModifiable) || !ToolStack.isInitialized(result)) {
            return;
        }
        Container inventory = event.getInventory();
        List<ItemStack> parts = new ArrayList<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            parts.add(inventory.getItem(i));
        }
        ToolStack tool = ToolStack.from(result);
        if (apply(tool, parts)) {
            tool.rebuildStats();
            tool.updateStack(result);
        }
    }

    /** Adds the forging modifiers the parts call for to a freshly built tool; true when it changed. */
    public static boolean apply(ToolStack tool, List<ItemStack> parts) {
        Optional<ForgeQuality> quality = Optional.empty();
        Optional<Temper> temper = Optional.empty();
        for (ItemStack part : parts) {
            Forged forged = part.isEmpty() ? null : part.get(Forge.FORGED.get());
            if (forged == null) {
                continue;
            }
            quality = Optional.of(quality.map(q -> ForgeQuality.min(q, forged.quality())).orElse(forged.quality()));
            if (temper.isEmpty()) {
                temper = forged.temper();
            }
        }
        boolean changed = false;
        if (quality.isPresent() && quality.get() != ForgeQuality.PLAIN) {
            changed |= add(tool, qualityModifier(quality.get()));
            if (quality.get() == ForgeQuality.MASTERWORK) {
                changed |= add(tool, TinkersModifiers.SOCKET);
            }
        }
        if (temper.isPresent()) {
            changed |= add(tool, temperModifier(temper.get()));
        }
        return changed;
    }

    public static ModifierId qualityModifier(ForgeQuality quality) {
        return new ModifierId(ExileTinkers.id("quality_" + quality.id()));
    }

    public static ModifierId temperModifier(Temper temper) {
        return new ModifierId(ExileTinkers.id("temper_" + temper.id()));
    }

    private static boolean add(ToolStack tool, ModifierId id) {
        if (tool.getUpgrades().getLevel(id) > 0) {
            return false;
        }
        tool.addModifier(id, 1);
        return true;
    }
}
