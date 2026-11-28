package com.cybersicilian.exile_core.event;

import com.cybersicilian.exile.rules.Food;
import com.cybersicilian.exile_core.data.ExileXp;
import com.cybersicilian.exile_core.data.FoodTable;
import com.cybersicilian.exile_core.data.PlayerData;
import com.cybersicilian.exile_core.data.SkillXpTable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Work spends calories and earns skill XP; eating refills calories and fills the stomach; living burns calories.
 * The vanilla hunger bar is driven from the calorie reserve, so it is a gauge, not a second food system.
 */
public final class WorkEvents {
    /** Calories burned per second at rest: 1,200 over a 20-minute day, so a full reserve lasts about 2.5 days idle. */
    static final double REST_PER_SECOND = 1.0;
    /** Sprinting and swimming burn this many times the rest rate. */
    static final double EXERTION = 4.0;

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) return;
        SkillXpTable.Award a = SkillXpTable.INSTANCE.forBlock(event.getState());
        PlayerData data = ExileXp.of(player);
        data.calories().drain(a == null ? SkillXpTable.BASE_WORK_CALORIES : a.calories());
        if (a != null) ExileXp.award(player, a.skill(), a.xp());
    }

    @SubscribeEvent
    public void onEat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        FoodProperties vanilla = event.getItem().getFoodProperties(player);
        Food food = FoodTable.INSTANCE.forStack(event.getItem(), vanilla);
        if (food == null) return;
        PlayerData data = ExileXp.of(player);
        data.calories().eat(food.calories());
        data.stomach().eat(food, 1.0); // freshness joins with spoilage (#21)
    }

    @SubscribeEvent
    public void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()) return;
        if (player.tickCount % 20 != 0) return;
        PlayerData data = ExileXp.of(player);
        boolean exerting = player.isSprinting() || player.isSwimming();
        data.calories().drain(REST_PER_SECOND * (exerting ? EXERTION : 1.0));
        FoodData food = player.getFoodData();
        food.setFoodLevel((int) Math.ceil(data.calories().fraction() * 20));
        food.setSaturation(0);
    }
}
