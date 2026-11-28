package com.cybersicilian.exile_frontier.foundry;

import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The pack's opening: every player's first login puts them in a sealed cryopod in the Wake Hall, on top of the
 * Sunken Foundry. Their sight swims back, the glass shatters, and they step out with the Foundry's stair in
 * front of them. Later arrivals take the next sealed pod; once all are open they share.
 */
public final class CryoWake {
    /** Ticks between waking in the pod and the glass giving way. */
    static final int THAW_TICKS = 60;

    private static final Map<UUID, Thaw> THAWING = new ConcurrentHashMap<>();

    private record Thaw(CryoData.Pod pod, int[] ticks) {
    }

    private CryoWake() {
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.getServer();
        CryoData cryo = CryoData.get(server);
        if (cryo.hasWoken(player.getUUID())) {
            return;
        }
        CryoData.Pod pod = cryo.nextPod(player.getUUID());
        if (pod == null) {
            return;
        }
        ServerLevel overworld = server.overworld();
        player.teleportTo(overworld, pod.at.getX() + 0.5, pod.at.getY(), pod.at.getZ() + 0.5,
                pod.out.toYRot(), 10.0F);
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, THAW_TICKS + 20, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, THAW_TICKS + 80, 2, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 0, false, true));
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 60, 30));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("exile_frontier.cryo.subtitle")));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("exile_frontier.cryo.title")));
        overworld.playSound(null, pod.at, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.6F);
        pod.sealed = false; // claimed now, so a second sleeper arriving mid-thaw gets the next pod
        cryo.markWoken(player.getUUID());
        THAWING.put(player.getUUID(), new Thaw(pod, new int[]{THAW_TICKS}));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (THAWING.isEmpty()) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        Iterator<Map.Entry<UUID, Thaw>> it = THAWING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Thaw> e = it.next();
            Thaw thaw = e.getValue();
            int ticks = --thaw.ticks()[0];
            if (ticks == THAW_TICKS / 2) {
                level.playSound(null, thaw.pod().at, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 0.5F);
            }
            if (ticks > 0) {
                continue;
            }
            it.remove();
            open(level, thaw.pod());
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(e.getKey());
            if (player != null) {
                player.displayClientMessage(Component.translatable("exile_frontier.cryo.open"), true);
            }
        }
    }

    /** Shatters a pod's glass front, in a burst of frost. */
    static void open(ServerLevel level, CryoData.Pod pod) {
        BlockPos front = pod.at.relative(pod.out);
        for (BlockPos p : new BlockPos[]{front, front.above()}) {
            if (level.getBlockState(p).is(FrontierRegistries.CRYOPOD_GLASS.get())) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            level.sendParticles(ParticleTypes.SNOWFLAKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5,
                    14, 0.4, 0.4, 0.4, 0.02);
            level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5,
                    6, 0.3, 0.3, 0.3, 0.01);
        }
        level.playSound(null, front, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
    }
}
