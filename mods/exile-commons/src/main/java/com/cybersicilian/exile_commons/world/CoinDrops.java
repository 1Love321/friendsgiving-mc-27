package com.cybersicilian.exile_commons.world;

import com.cybersicilian.exile_commons.economy.Coins;
import com.cybersicilian.exile_commons.registry.CommonsRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Hostile mobs drop coins, but only when a player killed them, so farms don't mint money (design bible).
 * About one copper per two points of max health, with some spread. Bosses get their own loot tables.
 */
public final class CoinDrops {
    private CoinDrops() {
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity mob = event.getEntity();
        if (mob.level().isClientSide || !(mob instanceof Enemy) || !(event.getSource().getEntity() instanceof Player)) {
            return;
        }
        double base = mob.getMaxHealth() / 2.0;
        long copper = Math.max(1, Math.round(base * (0.75 + mob.getRandom().nextDouble() * 0.5)));
        long[] split = Coins.split(copper);
        for (int i = 0; i < 4; i++) {
            if (split[i] > 0) {
                ItemStack stack = new ItemStack(CommonsRegistries.coin(Coins.Kind.values()[i]), (int) split[i]);
                event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), stack));
            }
        }
    }
}
