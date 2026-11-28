package com.cybersicilian.exile_core.food;

import com.cybersicilian.exile.rules.Food;
import com.cybersicilian.exile.rules.SkillRules;
import com.cybersicilian.exile.rules.Stomach;
import com.cybersicilian.exile_core.data.ExileXp;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * {@code /exile food}: the stomach, variety hearts, dish boosts and the held food's stage, until the Ledger's food
 * page exists. {@code /exile food age <days>} (operators) ages the held stack, for testing spoilage.
 */
final class FoodCommand {
    private FoodCommand() {}

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("exile").then(Commands.literal("food")
                .executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    Stomach s = ExileXp.of(p).stomach();
                    FoodState st = p.getData(ExileFood.STATE);
                    long now = p.level().getGameTime();
                    say(ctx.getSource(), String.format("Calories %.0f / %d", ExileXp.of(p).calories().calories(), ExileXp.of(p).calories().max()));
                    say(ctx.getSource(), String.format("Meals x%.2f: density %.2f, balance %.2f, variety %.2f",
                            s.mealsMultiplier(), s.density(), s.balance(), s.variety()));
                    say(ctx.getSource(), String.format("Variety hearts %.1f from %d dishes ever eaten", st.varietyHearts(), st.eatenEver().size()));
                    for (SkillRules.Boost b : ExileXp.of(p).progress().boosts().values()) {
                        if (b.untilTick() > now) say(ctx.getSource(), String.format("Boost %s +%d, %d min left", b.skill().id(), b.amount(), (b.untilTick() - now) / 1200));
                    }
                    ItemStack held = p.getMainHandItem();
                    Food f = FoodStacks.food(held);
                    if (f != null) {
                        FoodStamp stamp = held.get(ExileFood.STAMP.get());
                        long today = FoodStacks.today(p.level());
                        say(ctx.getSource(), String.format("%s: %s tier, %s, %d Cal, grade %d", f.id(), f.tier().id(),
                                FoodStacks.stage(held, today).name().toLowerCase(), f.calories(), stamp == null ? 0 : stamp.grade()));
                    }
                    return 1;
                })
                .then(Commands.literal("age").requires(src -> src.hasPermission(2))
                        .then(Commands.argument("days", IntegerArgumentType.integer(0, 1000)).executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            ItemStack held = p.getMainHandItem();
                            FoodStamp s = held.get(ExileFood.STAMP.get());
                            if (s == null) {
                                say(ctx.getSource(), "The held item has no batch day");
                                return 0;
                            }
                            int days = IntegerArgumentType.getInteger(ctx, "days");
                            held.set(ExileFood.STAMP.get(), new FoodStamp(s.batchDay() - days, s.grade(), s.cookLevel(),
                                    s.freshDays(), s.rotDays(), s.rots()));
                            say(ctx.getSource(), "Aged by " + days + " days");
                            return 1;
                        })))));
    }

    private static void say(CommandSourceStack src, String line) {
        src.sendSuccess(() -> Component.literal(line), false);
    }
}
