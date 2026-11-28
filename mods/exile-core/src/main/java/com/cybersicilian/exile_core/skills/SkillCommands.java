package com.cybersicilian.exile_core.skills;

import com.cybersicilian.exile.rules.Attribute;
import com.cybersicilian.exile.rules.Background;
import com.cybersicilian.exile.rules.Feats;
import com.cybersicilian.exile.rules.Perks;
import com.cybersicilian.exile.rules.Progress;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile_core.data.ExileXp;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Typing is one of the pack's allowed interfaces, so until the Ledger's star pages exist the constellations are read
 * and spent by command: {@code /exile skill <skill>}, {@code /exile perk <node>}, {@code /exile attribute <pick>},
 * {@code /exile feat [id]}, {@code /exile background [id]}, {@code /exile legendary <skill>} and {@code /exile flaw}.
 */
public final class SkillCommands {
    private SkillCommands() {}

    static final SuggestionProvider<CommandSourceStack> SKILLS = (c, b) ->
            SharedSuggestionProvider.suggest(Arrays.stream(Skill.values()).map(Skill::id), b);
    static final SuggestionProvider<CommandSourceStack> ATTRS = (c, b) ->
            SharedSuggestionProvider.suggest(Arrays.stream(Attribute.values()).map(Attribute::id), b);
    static final SuggestionProvider<CommandSourceStack> FEATS = (c, b) ->
            SharedSuggestionProvider.suggest(SkillTable.feats().keySet(), b);
    static final SuggestionProvider<CommandSourceStack> BACKGROUNDS = (c, b) ->
            SharedSuggestionProvider.suggest(SkillTable.backgrounds().keySet(), b);
    static final SuggestionProvider<CommandSourceStack> NODES = (c, b) -> {
        ServerPlayer p = c.getSource().getPlayer();
        if (p == null) return b.buildFuture();
        Progress pr = ExileXp.of(p).progress();
        return SharedSuggestionProvider.suggest(Arrays.stream(Skill.values())
                .flatMap(s -> SkillTable.constellation(s).stream())
                .flatMap(con -> con.nodes().stream())
                .filter(n -> pr.check(n) == Perks.TakeResult.OK)
                .map(Perks.Node::id), b);
    };

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("exile")
                .then(Commands.literal("skill").then(Commands.argument("skill", StringArgumentType.word()).suggests(SKILLS)
                        .executes(SkillCommands::showSkill)))
                .then(Commands.literal("perk").then(Commands.argument("node", StringArgumentType.string()).suggests(NODES)
                        .executes(SkillCommands::takePerk)))
                .then(Commands.literal("attribute").then(Commands.argument("pick", StringArgumentType.word()).suggests(ATTRS)
                        .executes(SkillCommands::pickAttribute)))
                .then(Commands.literal("feat").executes(SkillCommands::listFeats)
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(FEATS)
                                .executes(SkillCommands::takeFeat)))
                .then(Commands.literal("background").executes(SkillCommands::listBackgrounds)
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(BACKGROUNDS)
                                .executes(SkillCommands::chooseBackground)))
                .then(Commands.literal("legendary").then(Commands.argument("skill", StringArgumentType.word()).suggests(SKILLS)
                        .executes(SkillCommands::legendary)))
                .then(Commands.literal("flaw").executes(SkillCommands::buyOffFlaw)));
    }

    private static void say(CommandContext<CommandSourceStack> c, String key, Object... args) {
        c.getSource().sendSuccess(() -> Component.translatable(key, args), false);
    }

    private static Skill skill(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        String id = StringArgumentType.getString(c, "skill");
        return Skill.byId(id).orElseThrow(() -> new SimpleCommandExceptionType(Component.translatable("exile_core.cmd.no_skill", id)).create());
    }

    static int showSkill(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Skill s = skill(c);
        Progress pr = ExileXp.of(p).progress();
        say(c, "exile_core.cmd.skill_header", Component.translatable("exile_core.skill." + s.id()), pr.level(s), pr.xp(s),
                pr.ringCap(s), pr.legendary(s));
        SkillTable.def(s).ifPresent(def -> {
            def.bonuses().forEach((stat, at99) -> say(c, "exile_core.cmd.bonus",
                    String.format(Locale.ROOT, "%+.1f%s", ExileSkills.bonus(p, stat) * (at99 >= 2 ? 1 : 100), at99 >= 2 ? "" : "%"),
                    def.bonusText().get(stat)));
            for (Perks.Node n : def.constellation().nodes()) {
                String mark = pr.has(n.id()) ? "*" : pr.check(n) == Perks.TakeResult.OK ? "+" : " ";
                say(c, "exile_core.cmd.node", mark, n.id(), n.name(), n.level(), n.text());
            }
        });
        return 1;
    }

    static int takePerk(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(c, "node");
        Perks.Node node = SkillTable.node(id).orElse(null);
        if (node == null) {
            say(c, "exile_core.cmd.no_node", id);
            return 0;
        }
        Perks.TakeResult r = ExileXp.of(p).progress().take(node);
        say(c, "exile_core.perk." + r.name().toLowerCase(Locale.ROOT), node.name(), node.level());
        return r == Perks.TakeResult.OK ? 1 : 0;
    }

    static int pickAttribute(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Attribute a = Attribute.byId(StringArgumentType.getString(c, "pick")).orElse(null);
        if (a == null || !ExileXp.of(p).progress().pickAttribute(a)) {
            say(c, "exile_core.cmd.no_pick");
            return 0;
        }
        say(c, "exile_core.cmd.picked", Component.translatable("exile_core.attribute." + a.id()), ExileXp.of(p).progress().attribute(a));
        return 1;
    }

    static int listFeats(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Progress pr = ExileXp.of(p).progress();
        say(c, "exile_core.cmd.feats_header", pr.featsFree(), pr.featsEarned());
        for (Feats.Feat f : SkillTable.feats().values()) {
            say(c, "exile_core.cmd.feat", pr.hasFeat(f.id()) ? "*" : " ", f.id(), f.name(), f.text());
        }
        return 1;
    }

    static int takeFeat(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(c, "id");
        Feats.TakeResult r = ExileXp.of(p).progress().takeFeat(id, SkillTable.feats().keySet());
        Feats.Feat f = SkillTable.feats().get(id);
        say(c, "exile_core.feat." + r.name().toLowerCase(Locale.ROOT), f == null ? id : f.name());
        return r == Feats.TakeResult.OK ? 1 : 0;
    }

    static int listBackgrounds(CommandContext<CommandSourceStack> c) {
        for (Background b : SkillTable.backgrounds().values()) {
            say(c, "exile_core.cmd.background", b.id(), b.name(), b.headStart().get(0).id(), b.headStart().get(1).id(),
                    b.traitText(), b.flawText());
        }
        return 1;
    }

    static int chooseBackground(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Background b = SkillTable.backgrounds().get(StringArgumentType.getString(c, "id"));
        if (b == null || !ExileXp.of(p).progress().chooseBackground(b)) {
            say(c, "exile_core.cmd.background_taken");
            return 0;
        }
        say(c, "exile_core.cmd.background_chosen", b.name());
        return 1;
    }

    static int legendary(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Skill s = skill(c);
        boolean ok = SkillTable.constellation(s).map(con -> ExileXp.of(p).progress().makeLegendary(s, con)).orElse(false);
        say(c, ok ? "exile_core.cmd.legendary" : "exile_core.cmd.not_legendary", Component.translatable("exile_core.skill." + s.id()));
        return ok ? 1 : 0;
    }

    static int buyOffFlaw(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        boolean ok = ExileXp.of(p).progress().buyOffFlaw();
        say(c, ok ? "exile_core.cmd.flaw_off" : "exile_core.cmd.flaw_kept");
        return ok ? 1 : 0;
    }
}
