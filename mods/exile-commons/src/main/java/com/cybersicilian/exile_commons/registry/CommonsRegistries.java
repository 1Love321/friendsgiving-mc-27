package com.cybersicilian.exile_commons.registry;

import com.cybersicilian.exile_commons.ExileCommons;
import com.cybersicilian.exile_commons.economy.Coins;
import com.cybersicilian.exile_commons.world.CoinItem;
import com.cybersicilian.exile_commons.world.TownspersonEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import com.cybersicilian.exile_commons.world.OutpostDeedItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CommonsRegistries {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ExileCommons.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<TownspersonEntity>> TOWNSPERSON = ENTITIES.register("townsperson",
            () -> EntityType.Builder.<TownspersonEntity>of(TownspersonEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build(ExileCommons.MOD_ID + ":townsperson"));
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExileCommons.MOD_ID);

    // 100 of a coin make one of the next, so a stack of 100 is the most you'd ever hold of one kind.
    public static final DeferredItem<CoinItem> COPPER_COIN = ITEMS.register("copper_coin",
            () -> new CoinItem(Coins.Kind.COPPER, new Item.Properties().stacksTo(100)));
    public static final DeferredItem<CoinItem> SILVER_COIN = ITEMS.register("silver_coin",
            () -> new CoinItem(Coins.Kind.SILVER, new Item.Properties().stacksTo(100)));
    public static final DeferredItem<CoinItem> GOLD_COIN = ITEMS.register("gold_coin",
            () -> new CoinItem(Coins.Kind.GOLD, new Item.Properties().stacksTo(100).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<CoinItem> PLATINUM_COIN = ITEMS.register("platinum_coin",
            () -> new CoinItem(Coins.Kind.PLATINUM, new Item.Properties().stacksTo(100).rarity(Rarity.RARE)));

    public static final DeferredItem<OutpostDeedItem> OUTPOST_DEED = ITEMS.register("outpost_deed",
            () -> new OutpostDeedItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    private CommonsRegistries() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
    }

    public static CoinItem coin(Coins.Kind kind) {
        return switch (kind) {
            case COPPER -> COPPER_COIN.get();
            case SILVER -> SILVER_COIN.get();
            case GOLD -> GOLD_COIN.get();
            case PLATINUM -> PLATINUM_COIN.get();
        };
    }

    public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(COPPER_COIN.get());
            event.accept(SILVER_COIN.get());
            event.accept(GOLD_COIN.get());
            event.accept(PLATINUM_COIN.get());
            event.accept(OUTPOST_DEED.get());
        }
    }
}
