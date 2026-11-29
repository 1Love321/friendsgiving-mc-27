package com.cybersicilian.exile_core.compat;

import com.cybersicilian.exile_core.ExileCore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * Wires the roster's third-party mods into Exile Core's systems (design bible: One mod feel, and Skills and perks tab:
 * every action trains exactly one skill). Most wiring is data: skill XP, weapon tags, furniture and machine XP files
 * under {@code data/exile_core/}. The classes here are the small event glue, one per mod, each loaded only when its
 * mod is. The full map is docs/wiring.md.
 */
public final class ExileCompat {
    public static final String CREATE = "create";
    public static final String AE2 = "ae2";
    public static final String ORITECH = "oritech";
    public static final String DYNAMIC_TREES = "dynamictrees";
    public static final String APOTHEOSIS = "apotheosis";
    public static final String TINKERS = "tconstruct";
    /** Ender IO: the energy conduits, as four wire colours (compat/enderio). */
    public static final String ENDERIO = "enderio";

    private ExileCompat() {}

    /** Called once from Exile Core's constructor. */
    public static void init(IEventBus modBus) {
        CompatAttachments.TYPES.register(modBus);
        IEventBus game = NeoForge.EVENT_BUS;
        game.register(new MachineBuilding());
        game.addListener((AddReloadListenerEvent e) -> e.addListener(MachineXpTable.INSTANCE));

        ModList mods = ModList.get();
        if (mods.isLoaded(CREATE)) CreateCompat.init(game);
        if (mods.isLoaded(AE2)) Ae2Compat.init(game);
        if (mods.isLoaded(ORITECH)) OritechCompat.init(game);
        if (mods.isLoaded(DYNAMIC_TREES)) DynamicTreesCompat.init(game);
        if (mods.isLoaded(APOTHEOSIS)) ApotheosisCompat.init(game);
        if (mods.isLoaded(TINKERS)) TinkersCompat.init(game);
        if (mods.isLoaded(ENDERIO)) com.cybersicilian.exile_core.compat.enderio.EnergyWires.init(modBus);
        // Golem automata (automata/): Friends&Foes' tuff and copper golems as bodies; Iron's mana winds cells.
        if (mods.isLoaded(com.cybersicilian.exile_core.compat.friendsandfoes.FriendsAndFoesGolems.MODID)) {
            com.cybersicilian.exile_core.compat.friendsandfoes.FriendsAndFoesGolems.init(modBus);
        }
        if (mods.isLoaded(com.cybersicilian.exile_core.compat.irons.IronsMana.MODID)) {
            com.cybersicilian.exile_core.compat.irons.IronsMana.init();
        }
        ExileCore.LOGGER.info("Exile Core compat: machine namespaces {}", MachineBuilding.watched());
    }
}
