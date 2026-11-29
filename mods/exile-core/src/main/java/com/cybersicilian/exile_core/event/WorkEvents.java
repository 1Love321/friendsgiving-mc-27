package com.cybersicilian.exile_core.event;

import com.cybersicilian.exile_core.data.ExileXp;
import com.cybersicilian.exile_core.data.PlayerData;
import com.cybersicilian.exile_core.data.SkillXpTable;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Work spends calories and earns skill XP. Eating, living and the hunger gauge moved to the food system
 * ({@code com.cybersicilian.exile_core.food.FoodEvents}).
 */
public final class WorkEvents {
    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) return;
        SkillXpTable.Award a = SkillXpTable.INSTANCE.forBlock(event.getState());
        PlayerData data = ExileXp.of(player);
        data.calories().drain(a == null ? SkillXpTable.BASE_WORK_CALORIES : a.calories());
        if (a != null) ExileXp.award(player, a.skill(), a.xp());
    }
}
