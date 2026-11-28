package com.cybersicilian.exile_commons.world;

import com.cybersicilian.exile_commons.ExileCommons;
import com.cybersicilian.exile_commons.economy.Coins;
import com.cybersicilian.exile_commons.economy.CommodityRegistry;
import com.cybersicilian.exile_commons.keeping.ChunkKeeping;
import com.cybersicilian.exile_commons.town.Profession;
import com.cybersicilian.exile_commons.town.Settlement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Runs each settlement's daily step and the chunk-keeping upkeep once per in-game day. Settlements simulate
 * from their ledgers, so they need no loaded chunks; a server that was off catches up at most a week.
 */
public final class DailyTick {
    public static final int MAX_CATCH_UP_DAYS = 7;
    // Replaced from data packs in a later slice; the defaults match the plan.
    public static CommodityRegistry goods = CommodityRegistry.defaults();
    public static Map<String, Profession> professions = Profession.defaults();
    public static int serverCap = ChunkKeeping.DEFAULT_SERVER_CAP;

    private DailyTick() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        long day = server.overworld().getDayTime() / 24000L;
        SettlementData data = SettlementData.get(server);
        if (data.lastDay() < 0) {
            data.setLastDay(day);
            return;
        }
        long days = Math.min(MAX_CATCH_UP_DAYS, day - data.lastDay());
        if (days <= 0) {
            return;
        }
        for (long i = 0; i < days; i++) {
            runDay(server, data, data.lastDay() + i + 1);
        }
        data.setLastDay(day);
    }

    public static void runDay(MinecraftServer server, SettlementData data, long day) {
        for (SettlementData.Town town : data.towns()) {
            Settlement.DayReport report = town.settlement.step(goods, professions, UUID::randomUUID);
            if (report.tierChanged()) {
                ExileCommons.LOG.info("{} is now a {}", town.settlement.name, report.tier());
            }
            ensureTownClaim(server, data, town, day);
        }
        upkeep(server, data);
        data.setDirty();
    }

    /** A town keeps its own ground by tier; this keeps its claim in step with its tier. */
    private static void ensureTownClaim(MinecraftServer server, SettlementData data, SettlementData.Town town, long day) {
        Settlement s = town.settlement;
        ChunkKeeping.Claim own = null;
        for (ChunkKeeping.Claim c : data.claims()) {
            if (!c.outpost && c.town.equals(s.id)) {
                own = c;
            }
        }
        int radius = s.tier.townKeepSide() == 0 ? -1 : s.tier.townKeepRadius;
        if (radius < 0) {
            if (own != null) {
                ChunkKeeping.Claim gone = own;
                level(server, data.claimDimension(gone)).ifPresent(l -> Keeping.apply(l, gone, false));
                data.removeClaim(gone);
            }
            return;
        }
        if (own == null) {
            own = new ChunkKeeping.Claim(UUID.randomUUID(), s.id, s.id, false,
                    SectionPos.blockToSectionCoord(town.center.getX()), SectionPos.blockToSectionCoord(town.center.getZ()),
                    radius, day);
            data.addClaim(own, town.dimension);
        }
        own.radius = radius;
    }

    private static void upkeep(MinecraftServer server, SettlementData data) {
        List<ChunkKeeping.Claim> claims = new ArrayList<>(data.claims());
        // Release everything first, so a claim that shrank or lapsed leaves no stray tickets; re-force the kept.
        for (ChunkKeeping.Claim c : claims) {
            level(server, data.claimDimension(c)).ifPresent(l -> Keeping.apply(l, c, false));
        }
        for (ChunkKeeping.Outcome o : ChunkKeeping.upkeep(claims, data::pay, serverCap)) {
            ChunkKeeping.Claim c = o.claim();
            boolean keep = o.status() == ChunkKeeping.Status.KEPT || o.status() == ChunkKeeping.Status.WARNED;
            level(server, data.claimDimension(c)).ifPresent(l -> Keeping.apply(l, c, keep));
            if (o.paid() > 0) {
                data.town(c.town).ifPresent(t -> t.settlement.market.addTreasury(o.paid() - o.sunk()));
            }
            if (c.outpost && o.status() != ChunkKeeping.Status.KEPT) {
                ServerPlayer payer = server.getPlayerList().getPlayer(c.payer);
                if (payer != null) {
                    payer.sendSystemMessage(Component.translatable(
                            "message.exile_commons.outpost." + o.status().name().toLowerCase(),
                            c.chunkX, c.chunkZ, Coins.format(c.dailyFee())));
                }
            }
        }
    }

    private static java.util.Optional<ServerLevel> level(MinecraftServer server, String dimension) {
        if (dimension == null) {
            return java.util.Optional.of(server.overworld());
        }
        ResourceKey<net.minecraft.world.level.Level> key =
                ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dimension));
        return java.util.Optional.ofNullable(server.getLevel(key));
    }
}
