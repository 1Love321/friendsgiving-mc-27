package com.cybersicilian.exile_frontier.registry;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.boss.CastCopyProjectile;
import com.cybersicilian.exile_frontier.boss.CrackedTuningForkItem;
import com.cybersicilian.exile_frontier.boss.FoundryKeeperEntity;
import com.cybersicilian.exile_frontier.boss.TollingBellEntity;
import com.cybersicilian.exile_frontier.boss.TollingRingEntity;
import com.cybersicilian.exile_frontier.foundry.DescentGateBlock;
import com.cybersicilian.exile_frontier.foundry.FoundryBarrierBlock;
import com.cybersicilian.exile_frontier.resident.HousingLedgerItem;
import com.cybersicilian.exile_frontier.resident.ResidentEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FrontierRegistries {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ExileFrontier.MOD_ID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ExileFrontier.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExileFrontier.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExileFrontier.MOD_ID);

    // Entities
    public static final DeferredHolder<EntityType<?>, EntityType<ResidentEntity>> RESIDENT = ENTITIES.register("resident",
            () -> EntityType.Builder.<ResidentEntity>of(ResidentEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build(ExileFrontier.MOD_ID + ":resident"));
    public static final DeferredHolder<EntityType<?>, EntityType<TollingRingEntity>> TOLLING_RING = ENTITIES.register("tolling_ring",
            () -> EntityType.Builder.<TollingRingEntity>of(TollingRingEntity::new, MobCategory.MONSTER)
                    .sized(4.0F, 1.5F).fireImmune().clientTrackingRange(16).build(ExileFrontier.MOD_ID + ":tolling_ring"));
    public static final DeferredHolder<EntityType<?>, EntityType<TollingBellEntity>> TOLLING_BELL = ENTITIES.register("tolling_bell",
            () -> EntityType.Builder.<TollingBellEntity>of(TollingBellEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.9F).fireImmune().clientTrackingRange(10).build(ExileFrontier.MOD_ID + ":tolling_bell"));

    public static final DeferredHolder<EntityType<?>, EntityType<FoundryKeeperEntity>> FOUNDRY_KEEPER = ENTITIES.register("foundry_keeper",
            () -> EntityType.Builder.<FoundryKeeperEntity>of(FoundryKeeperEntity::new, MobCategory.MONSTER)
                    .sized(1.4F, 3.2F).fireImmune().clientTrackingRange(12).build(ExileFrontier.MOD_ID + ":foundry_keeper"));
    public static final DeferredHolder<EntityType<?>, EntityType<CastCopyProjectile>> CAST_COPY = ENTITIES.register("cast_copy",
            () -> EntityType.Builder.<CastCopyProjectile>of(CastCopyProjectile::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(10).build(ExileFrontier.MOD_ID + ":cast_copy"));

    // Blocks: the Descent (Foundry floor, down to the Nether) and the Ascent (Nether landing, back up).
    private static BlockBehaviour.Properties gateProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1.0F, 3600000.0F)
                .sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 7).noLootTable();
    }

    public static final DeferredBlock<Block> DESCENT_GATE = BLOCKS.registerBlock("descent_gate",
            p -> new DescentGateBlock(true, p), gateProperties());
    public static final DeferredBlock<Block> ASCENT_GATE = BLOCKS.registerBlock("ascent_gate",
            p -> new DescentGateBlock(false, p), gateProperties());

    public static final DeferredBlock<Block> CAST_LOCK = BLOCKS.registerBlock("cast_lock",
            p -> new FoundryBarrierBlock(FoundryBarrierBlock.Mode.CAST_LOCK, p), gateProperties().noOcclusion());
    public static final DeferredBlock<Block> KEEPER_SEAL = BLOCKS.registerBlock("keeper_seal",
            p -> new FoundryBarrierBlock(FoundryBarrierBlock.Mode.KEEPER_SEAL, p), gateProperties());

    // Items
    public static final DeferredItem<Item> HOUSING_LEDGER = ITEMS.registerItem("housing_ledger",
            HousingLedgerItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> CRACKED_TUNING_FORK = ITEMS.registerItem("cracked_tuning_fork",
            CrackedTuningForkItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
    /** The Tolling Ring's boss core. It gates the Create brass tier and starts Starfall craters. */
    public static final DeferredItem<Item> TUNED_CORE = ITEMS.registerSimpleItem("tuned_core",
            new Item.Properties().rarity(Rarity.RARE).fireResistant());
    /** Raw Bellbronze. Exile Tinkers turns it into a Tinkers head material; until then it is a plain ingot. */
    public static final DeferredItem<Item> BELLBRONZE_INGOT = ITEMS.registerSimpleItem("bellbronze_ingot",
            new Item.Properties());
    public static final DeferredItem<Item> BELL_SHARD = ITEMS.registerSimpleItem("bell_shard", new Item.Properties());

    /** The Foundry Keeper's boss core. It gates the Nether tier of Exile Tinkers casting (high-heat alloys). */
    public static final DeferredItem<Item> KEEPERS_CRUCIBLE = ITEMS.registerSimpleItem("keepers_crucible",
            new Item.Properties().rarity(Rarity.RARE).fireResistant());
    /** Scorchsteel: the Keeper's metal. Exile Tinkers turns it into a fire-touched head material. */
    public static final DeferredItem<Item> SCORCHSTEEL_INGOT = ITEMS.registerSimpleItem("scorchsteel_ingot",
            new Item.Properties().fireResistant());

    /** Opens one Cast Lock in the Sunken Foundry. Found in Foundry chests and on its guardians. */
    public static final DeferredItem<Item> CAST_KEY = ITEMS.registerSimpleItem("cast_key",
            new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<Item> TOLLING_RING_SPAWN_EGG = ITEMS.registerItem("tolling_ring_spawn_egg",
            p -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(TOLLING_RING, 0x8a5a2b, 0xe8c67a, p),
            new Item.Properties());
    public static final DeferredItem<Item> FOUNDRY_KEEPER_SPAWN_EGG = ITEMS.registerItem("foundry_keeper_spawn_egg",
            p -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(FOUNDRY_KEEPER, 0x2b2b30, 0xd8641e, p),
            new Item.Properties());
    public static final DeferredItem<Item> RESIDENT_SPAWN_EGG = ITEMS.registerItem("resident_spawn_egg",
            p -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(RESIDENT, 0x6b4f2e, 0x4f9e7c, p),
            new Item.Properties());

    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.exile_frontier"))
            .icon(() -> new ItemStack(TUNED_CORE.get()))
            .displayItems((params, out) -> List.of(HOUSING_LEDGER, CRACKED_TUNING_FORK, TUNED_CORE, BELLBRONZE_INGOT,
                    BELL_SHARD, KEEPERS_CRUCIBLE, SCORCHSTEEL_INGOT, CAST_KEY, TOLLING_RING_SPAWN_EGG, FOUNDRY_KEEPER_SPAWN_EGG,
                    RESIDENT_SPAWN_EGG).forEach(i -> out.accept(i.get())))
            .build());

    private FrontierRegistries() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
