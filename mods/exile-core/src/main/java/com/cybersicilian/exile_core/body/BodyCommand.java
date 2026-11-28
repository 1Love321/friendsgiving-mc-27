package com.cybersicilian.exile_core.body;

import com.cybersicilian.exile.rules.body.BodyHealth;
import com.cybersicilian.exile.rules.body.BodyPart;
import com.cybersicilian.exile.rules.body.HitLocator;
import com.cybersicilian.exile.rules.body.Sickness;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Debug commands for the body (typing is an allowed interface): {@code /exilebody show}, {@code hurt <part> <amount>},
 * {@code sicken <sickness>}, {@code cure <cure>}.
 */
final class BodyCommand {
    private BodyCommand() {}

    static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("exilebody").requires(s -> s.hasPermission(2))
                .then(Commands.literal("show").executes(BodyCommand::show))
                .then(Commands.literal("hurt")
                        .then(Commands.argument("part", StringArgumentType.word())
                                .then(Commands.argument("amount", FloatArgumentType.floatArg(0))
                                        .executes(BodyCommand::hurt))))
                .then(Commands.literal("sicken")
                        .then(Commands.argument("sickness", StringArgumentType.word()).executes(BodyCommand::sicken)))
                .then(Commands.literal("cure")
                        .then(Commands.argument("cure", StringArgumentType.word()).executes(BodyCommand::cure))));
    }

    private static int show(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        BodyHealth body = ExileBody.health(p);
        StringBuilder sb = new StringBuilder();
        if (body == null) {
            sb.append("No part health (First Aid not loaded). ");
        } else {
            for (BodyPart part : BodyPart.values()) {
                sb.append(part.id()).append(' ').append(String.format(Locale.ROOT, "%.1f/%d", body.health(part), body.max(part)));
                BodyData d = ExileBody.data(p);
                if (d.wounds.bandaged(part)) sb.append(" bandaged");
                if (d.wounds.splinted(part)) sb.append(" splinted");
                sb.append("; ");
            }
        }
        sb.append("sick: ").append(ExileBody.data(p).sicknesses.active());
        sb.append("; ").append(ExileBody.penalties(p));
        c.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
        return 1;
    }

    private static int hurt(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(c, "part");
        BodyPart part = BodyPart.byId(id).orElse(null);
        HitLocator.Kind kind = part != null ? HitLocator.Kind.DIRECTIONAL
                : "fall".equals(id) ? HitLocator.Kind.FALL
                : "starve".equals(id) ? HitLocator.Kind.STARVATION : HitLocator.Kind.UNLOCATED;
        ExileBody.hurt(p, part, FloatArgumentType.getFloat(c, "amount"), kind);
        return 1;
    }

    private static int sicken(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Sickness s = Sickness.byId(StringArgumentType.getString(c, "sickness")).orElse(null);
        if (s == null) {
            c.getSource().sendFailure(Component.literal("Unknown sickness"));
            return 0;
        }
        return ExileBody.sicken(p, s) ? 1 : 0;
    }

    private static int cure(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(c, "cure").toUpperCase(Locale.ROOT);
        for (Sickness.Cure cure : Sickness.Cure.values()) {
            if (cure.name().equals(id)) return ExileBody.cure(p, cure).size();
        }
        c.getSource().sendFailure(Component.literal("Unknown cure"));
        return 0;
    }
}
