package com.cybersicilian.exile_core.client;

import com.cybersicilian.exile_core.ExileCore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client-only setup. The pack's screens are drawn for GUI scale 3 (design bible: UI kit), so the first launch sets
 * it once. A marker file means a player's own later choice is never overwritten. The pack has no vanilla XP
 * ({@code event/VanillaXpRemoval}), so the XP bar and level number are never drawn.
 */
public final class ExileClient {
    public static final int DEFAULT_GUI_SCALE = 3;

    private ExileClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(ExileClient::applyFirstLaunchDefaults));
        com.cybersicilian.exile_core.ui.client.GhostIcons.init();
        com.cybersicilian.exile_core.client.keys.KeyContexts.init(modBus);
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre e) -> {
            if (e.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR) || e.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL))
                e.setCanceled(true);
        });
        com.cybersicilian.exile_core.cue.client.CueRenderer.init();
    }

    static void applyFirstLaunchDefaults() {
        Path marker = FMLPaths.CONFIGDIR.get().resolve(ExileCore.MODID).resolve("defaults-applied");
        if (Files.exists(marker)) return;
        Options options = Minecraft.getInstance().options;
        options.guiScale().set(DEFAULT_GUI_SCALE);
        options.save();
        try {
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, "guiScale=" + DEFAULT_GUI_SCALE + "\n");
        } catch (IOException ex) {
            ExileCore.LOGGER.warn("Could not write {}: {}", marker, ex.getMessage());
        }
    }
}
