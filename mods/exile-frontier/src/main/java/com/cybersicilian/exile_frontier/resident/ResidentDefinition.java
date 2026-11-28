package com.cybersicilian.exile_frontier.resident;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * One specialist, read from {@code data/<namespace>/residents/<name>.json}.
 *
 * @param name      display name
 * @param order     lower arrives first when several are eligible on the same dawn
 * @param arrival   what must be true before they come
 * @param workBlock a block that must be in their room (for example a Tinkers part builder), if any
 * @param trades    what they sell
 * @param lines     things they say when you talk to them
 */
public record ResidentDefinition(String name, int order, Arrival arrival, Optional<ResourceLocation> workBlock,
                                 List<Trade> trades, List<String> lines) {
    public static final Codec<ResidentDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(ResidentDefinition::name),
            Codec.INT.optionalFieldOf("order", 100).forGetter(ResidentDefinition::order),
            Arrival.CODEC.fieldOf("arrival").forGetter(ResidentDefinition::arrival),
            ResourceLocation.CODEC.optionalFieldOf("work_block").forGetter(ResidentDefinition::workBlock),
            Trade.CODEC.listOf().optionalFieldOf("trades", List.of()).forGetter(ResidentDefinition::trades),
            Codec.STRING.listOf().optionalFieldOf("lines", List.of()).forGetter(ResidentDefinition::lines)
    ).apply(i, ResidentDefinition::new));

    /**
     * When a resident may arrive. {@code always}; {@code player_has_item} (any online player carries one of
     * {@code items}); {@code flag} (a world flag such as {@code boss/tolling_ring} is set).
     */
    public record Arrival(String type, List<ResourceLocation> items, Optional<String> flag) {
        public static final Codec<Arrival> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("type").forGetter(Arrival::type),
                ResourceLocation.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Arrival::items),
                Codec.STRING.optionalFieldOf("flag").forGetter(Arrival::flag)
        ).apply(i, Arrival::new));
    }

    /** The first item in {@code items} that exists in this pack, so data can name a pack item and a fallback. */
    public record ItemChoice(List<ResourceLocation> items, int count) {
        public static final Codec<ItemChoice> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.listOf().fieldOf("items").forGetter(ItemChoice::items),
                Codec.INT.optionalFieldOf("count", 1).forGetter(ItemChoice::count)
        ).apply(i, ItemChoice::new));

        public Optional<Item> resolve() {
            return items.stream().map(BuiltInRegistries.ITEM::getOptional).flatMap(Optional::stream).findFirst();
        }

        public Optional<ItemStack> stack() {
            return resolve().map(item -> new ItemStack(item, count));
        }
    }

    public record Trade(ItemChoice cost, Optional<ItemChoice> extraCost, ItemChoice result, int maxUses) {
        public static final Codec<Trade> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemChoice.CODEC.fieldOf("cost").forGetter(Trade::cost),
                ItemChoice.CODEC.optionalFieldOf("extra_cost").forGetter(Trade::extraCost),
                ItemChoice.CODEC.fieldOf("result").forGetter(Trade::result),
                Codec.INT.optionalFieldOf("max_uses", 12).forGetter(Trade::maxUses)
        ).apply(i, Trade::new));
    }
}
