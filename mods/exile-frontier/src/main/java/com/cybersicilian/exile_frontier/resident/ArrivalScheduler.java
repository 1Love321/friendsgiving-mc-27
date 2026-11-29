package com.cybersicilian.exile_frontier.resident;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import com.cybersicilian.exile.rules.HomeScore;
import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.RoomScan;
import com.cybersicilian.exile_core.world.LevelBlockGrid;
import com.cybersicilian.exile_core.world.RoomSummaries;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The dawn check. Once per in-game day (and right after a room is registered, if nobody has arrived yet that day)
 * at most one resident moves in: the first, in arrival order, whose condition is met, who isn't already here or
 * away after dying, and whose needs a free valid room meets.
 */
public final class ArrivalScheduler {
    private ArrivalScheduler() {
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || level.getGameTime() % 20 != 0) {
            return;
        }
        TownData town = TownData.get(level.getServer());
        long day = level.getDayTime() / 24000L;
        if (day != town.lastDay) {
            town.lastDay = day;
            town.setDirty();
            tryArrival(level, town);
        }
    }

    public static void tryArrival(ServerLevel level, TownData town) {
        long day = level.getDayTime() / 24000L;
        if (town.lastArrivalDay == day || town.rooms.isEmpty()) {
            return;
        }
        List<BlockPos> freeRooms = new ArrayList<>();
        List<RoomScan.Room> checks = new ArrayList<>();
        for (Map.Entry<Long, String> room : town.rooms.entrySet()) {
            if (!room.getValue().isEmpty()) {
                continue;
            }
            BlockPos anchor = BlockPos.of(room.getKey());
            RoomScan.Room check = scan(level, anchor);
            if (HomeScore.bedroomProblems(check).isEmpty()) {
                freeRooms.add(anchor);
                checks.add(check);
            }
        }
        if (freeRooms.isEmpty()) {
            return;
        }
        for (Map.Entry<ResourceLocation, ResidentDefinition> entry : ResidentDefinitions.inArrivalOrder()) {
            String id = entry.getKey().toString();
            ResidentDefinition def = entry.getValue();
            if (town.isPresent(id) || town.isAway(id, level.getGameTime()) || !conditionMet(level, town, def.arrival())) {
                continue;
            }
            for (int i = 0; i < freeRooms.size(); i++) {
                if (hasWorkBlock(level, def, checks.get(i))) {
                    spawn(level, town, entry.getKey(), def, freeRooms.get(i));
                    town.lastArrivalDay = day;
                    return;
                }
            }
        }
    }

    static boolean conditionMet(ServerLevel level, TownData town, ResidentDefinition.Arrival arrival) {
        return switch (arrival.type()) {
            case "always" -> true;
            case "flag" -> arrival.flag().map(town::hasFlag).orElse(false);
            case "player_has_item" -> {
                for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                    if (player.getInventory().hasAnyMatching(stack -> arrival.items().contains(
                            BuiltInRegistries.ITEM.getKey(stack.getItem())))) {
                        yield true;
                    }
                }
                yield false;
            }
            default -> {
                ExileFrontier.LOG.warn("Unknown resident arrival type '{}'", arrival.type());
                yield false;
            }
        };
    }

    /** Scans the room around a position with Exile Core's one room scanner (#49). */
    static RoomScan.Room scan(ServerLevel level, BlockPos inside) {
        return RoomScan.scan(new LevelBlockGrid(level), new Pos(inside.getX(), inside.getY(), inside.getZ()),
                RoomScan.DEFAULT_MAX_VOLUME);
    }

    /** A specialist's work block counts when Core's room summary lists it (blocks with a block entity). */
    static boolean hasWorkBlock(ServerLevel level, ResidentDefinition def, RoomScan.Room room) {
        return def.workBlock().map(block -> RoomSummaries.of(level, room).has(block.toString())).orElse(true);
    }

    private static void spawn(ServerLevel level, TownData town, ResourceLocation id, ResidentDefinition def, BlockPos anchor) {
        ResidentEntity resident = FrontierRegistries.RESIDENT.get().create(level);
        if (resident == null) {
            return;
        }
        resident.moveTo(anchor.getX() + 0.5, anchor.getY(), anchor.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        resident.become(id, def, anchor);
        level.addFreshEntity(resident);
        town.arrived(id.toString(), resident.getUUID(), anchor);
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.translatable("exile_frontier.resident.arrived", def.name()), false);
    }
}
