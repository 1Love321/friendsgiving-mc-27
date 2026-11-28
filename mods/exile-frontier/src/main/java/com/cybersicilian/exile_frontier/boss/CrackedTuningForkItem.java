package com.cybersicilian.exile_frontier.boss;

import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Struck under an open night sky, it calls the Tolling Ring. One is used up per summon. */
public class CrackedTuningForkItem extends Item {
    public CrackedTuningForkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) {
            return InteractionResultHolder.success(stack);
        }
        if (!server.isNight()) {
            player.displayClientMessage(Component.translatable("exile_frontier.tuning_fork.day"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!server.canSeeSky(player.blockPosition().above())) {
            player.displayClientMessage(Component.translatable("exile_frontier.tuning_fork.sky"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!server.getEntitiesOfClass(TollingRingEntity.class, player.getBoundingBox().inflate(128.0)).isEmpty()) {
            player.displayClientMessage(Component.translatable("exile_frontier.tuning_fork.already"), true);
            return InteractionResultHolder.fail(stack);
        }
        TollingRingEntity ring = FrontierRegistries.TOLLING_RING.get().create(server);
        if (ring == null) {
            return InteractionResultHolder.fail(stack);
        }
        ring.moveTo(player.getX(), player.getY() + 14.0, player.getZ(), 0.0F, 0.0F);
        ring.setTarget(player);
        server.addFreshEntity(ring);
        server.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 3.0F, 0.7F);
        server.getServer().getPlayerList().broadcastSystemMessage(
                Component.translatable("exile_frontier.boss.tolling_ring.summoned"), false);
        stack.consume(1, player);
        return InteractionResultHolder.consume(stack);
    }
}
