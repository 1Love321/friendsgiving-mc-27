package com.cybersicilian.exile_legends.family;

import com.cybersicilian.exile_commons.town.TownEvents;
import com.cybersicilian.exile_legends.ExileLegends;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Marriage, children and the family tree (#674). Init after {@code FolkInit}, so births follow the folk day. */
public final class FamilyInit {
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExileLegends.MOD_ID);

    /** Given to a devoted townsperson, it asks them to marry you. Gold and an amethyst shard. */
    public static final DeferredItem<Item> RING = ITEMS.registerSimpleItem("betrothal_ring", new Item.Properties().stacksTo(1));

    private FamilyInit() {}

    public static void init(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(RING.get());
        });
        TownEvents.register(FamilyHooks.INSTANCE);
        // Before Legends' gift handler and the townsperson's own use: a ring is a question, not a gift.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, FamilyHooks::onInteract);
    }
}
