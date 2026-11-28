package com.cybersicilian.exile_commons;

import com.cybersicilian.exile_commons.registry.CommonsRegistries;
import com.cybersicilian.exile_commons.world.CoinDrops;
import com.cybersicilian.exile_commons.world.CommonsCommands;
import com.cybersicilian.exile_commons.world.DailyTick;
import com.cybersicilian.exile_commons.world.Keeping;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Exile Commons: settlements, their market and people, the four coins, and chunk keeping paid by the economy.
 * The economy itself is plain Java in economy/, town/, keeping/ and room/; this class wires it into the game.
 */
@Mod(ExileCommons.MOD_ID)
public final class ExileCommons {
    public static final String MOD_ID = "exile_commons";
    public static final Logger LOG = LogUtils.getLogger();

    public ExileCommons(IEventBus modBus, ModContainer container) {
        CommonsRegistries.register(modBus);
        modBus.addListener(Keeping::registerController);
        modBus.addListener(CommonsRegistries::creativeTab);

        NeoForge.EVENT_BUS.register(DailyTick.class);
        NeoForge.EVENT_BUS.register(CoinDrops.class);
        NeoForge.EVENT_BUS.addListener(CommonsCommands::register);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
