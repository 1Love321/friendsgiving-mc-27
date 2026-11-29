package com.cybersicilian.exile_core.congruency;

import com.cybersicilian.exile.rules.congruency.CongruencyAudit;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Wires the congruency audit: its data table, a report at server start, {@code /exile audit} and a game test. */
public final class CongruencyInit {
    private CongruencyInit() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGameTestsEvent e) -> {
            e.register(CongruencyGameTest.class);
            e.register(com.cybersicilian.exile_core.families.FamilyGameTest.class);
        });
        IEventBus game = NeoForge.EVENT_BUS;
        game.addListener((AddReloadListenerEvent e) -> {
            e.addListener(CongruencyTable.INSTANCE);
            e.addListener(com.cybersicilian.exile_core.families.FamilyTable.INSTANCE);
        });
        game.addListener((ServerStartedEvent e) -> Congruency.report(e.getServer()));
        game.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("exile")
                .then(Commands.literal("audit").requires(s -> s.hasPermission(2))
                        .executes(ctx -> show(ctx.getSource(), null))
                        .then(Commands.argument("family", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(CongruencyTable.INSTANCE.families().keySet(), b))
                                .executes(ctx -> show(ctx.getSource(), StringArgumentType.getString(ctx, "family")))))));
    }

    static int show(net.minecraft.commands.CommandSourceStack src, String family) {
        List<CongruencyAudit.Gap> gaps = Congruency.report(src.getServer());
        if (family != null) gaps = gaps.stream().filter(g -> g.family().equals(family)).toList();
        int total = gaps.size();
        src.sendSuccess(() -> Component.translatable("exile_core.audit.summary", total), false);
        gaps.stream().limit(20).forEach(g -> src.sendSuccess(() -> Component.literal(String.format("%s  %s  lacks %s (%.0f%% of siblings)",
                g.family(), g.member(), g.trait(), g.share() * 100)), false));
        return total == 0 ? 1 : 0;
    }
}
