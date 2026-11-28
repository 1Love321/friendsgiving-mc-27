package com.cybersicilian.exile_core.food.kitchen;

import com.cybersicilian.exile.rules.Kitchen;
import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.food.ExileFood;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.PlayerInvWrapper;

/**
 * The Cook's Table's view of its kitchen (food tab: Building a kitchen). A block is an appliance when it is in
 * {@code exile_core:kitchen/appliances}; its kinds are the {@code exile_core:kitchen/<kind>} tags it is in (oven,
 * stove, pot, prep, storage, ...), so Farmer's Delight, Create and our own blocks join by tag alone. An appliance in
 * no kind tag is a counter: it joins the kitchen and nothing more.
 */
public final class KitchenScanner {
    public static final TagKey<Block> APPLIANCES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "kitchen/appliances"));
    static final String KIND_PREFIX = "kitchen/";
    public static final String STORAGE = "storage";
    public static final String COUNTER = "counter";

    private KitchenScanner() {}

    public static Kitchen.Layout scan(Level level, BlockPos table) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        return Kitchen.scan(new Pos(table.getX(), table.getY(), table.getZ()), p -> {
            BlockState s = level.getBlockState(cursor.set(p.x(), p.y(), p.z()));
            if (s.is(ExileFood.COOKS_TABLE.get())) return Set.of(COUNTER);   // a second table joins, adding nothing
            return s.is(APPLIANCES) ? kinds(s) : null;
        }, ExileFood.CFG.maxKitchenBlocks());
    }

    static Set<String> kinds(BlockState s) {
        Set<String> k = s.getTags()
                .filter(t -> t.location().getNamespace().equals(ExileCore.MODID))
                .map(t -> t.location().getPath())
                .filter(p -> p.startsWith(KIND_PREFIX) && !p.equals("kitchen/appliances"))
                .map(p -> p.substring(KIND_PREFIX.length()))
                .collect(Collectors.toSet());
        return k.isEmpty() ? Set.of(COUNTER) : k;
    }

    /** Where ingredients come from: the cook's inventory first, then the kitchen's cupboards and larders. */
    public static List<IItemHandler> sources(Level level, Kitchen.Layout kitchen, Player cook) {
        List<IItemHandler> out = new ArrayList<>();
        if (cook != null) out.add(new PlayerInvWrapper(cook.getInventory()));
        for (Map.Entry<Pos, Set<String>> e : kitchen.blocks().entrySet()) {
            if (!e.getValue().contains(STORAGE)) continue;
            Pos p = e.getKey();
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, new BlockPos(p.x(), p.y(), p.z()), null);
            if (h != null) out.add(h);
        }
        return out;
    }
}
