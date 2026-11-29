package com.cybersicilian.exile_frontier.town;

import com.cybersicilian.exile_commons.economy.Commodity;
import com.cybersicilian.exile_commons.town.Townsperson;
import com.cybersicilian.exile_commons.world.DailyTick;
import com.cybersicilian.exile_commons.world.SettlementData;
import com.cybersicilian.exile_commons.world.TownspersonEntity;
import com.cybersicilian.exile_core.api.MockPlayers;
import com.cybersicilian.exile_frontier.ExileFrontier;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * #11 acceptance, landed under #243: Frontier's Wayfinder, Peddler and Mender arrive through Commons' dawn step from
 * Frontier's townsfolk data alone (Frontier has no resident code), and spawn as Commons townsperson entities. The
 * Peddler's and Mender's {@code holding} arrivals read the listed players in town, so the test logs in a mock player.
 */
@GameTestHolder(ExileFrontier.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ArrivalGameTest {
    private static final List<String> ARRIVALS =
            List.of("exile_frontier:wayfinder", "exile_frontier:peddler", "exile_frontier:mender");

    private ArrivalGameTest() {
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void frontierSpecialistsArriveThroughCommons(GameTestHelper helper) {
        var level = helper.getLevel();
        var server = level.getServer();
        BlockPos center = helper.absolutePos(new BlockPos(1, 1, 1));
        SettlementData data = SettlementData.get(server);
        SettlementData.Town town = data.found(level, center, "Arrival Test");
        town.settlement.freeBedrooms = 8;
        for (Commodity c : DailyTick.goods.all()) {
            if (c.food()) town.settlement.market.addStock(c.id(), 500);
        }
        ServerPlayer player = MockPlayers.join(helper, "arrival_test");
        try {
            player.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
            long day = Math.max(0, data.lastDay()) + 1;
            String wayfinder = dawn(server, data, town, day++);
            player.getInventory().add(new ItemStack(BuiltInRegistries.ITEM.get(
                    ResourceLocation.parse("exile_commons:copper_coin"))));
            String peddler = dawn(server, data, town, day++);
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(Items.POTION));
            String mender = dawn(server, data, town, day);
            List<String> got = List.of(wayfinder, peddler, mender);
            if (!got.equals(ARRIVALS)) {
                helper.fail("expected " + ARRIVALS + " to arrive in turn, got " + got);
                return;
            }
        } finally {
            MockPlayers.leave(player);
        }
        helper.succeedWhen(() -> {
            var near = level.getEntitiesOfClass(TownspersonEntity.class, new AABB(center).inflate(16));
            for (String id : ARRIVALS) {
                helper.assertTrue(near.stream().anyMatch(e -> e.residentId().map(Object::toString).filter(id::equals).isPresent()),
                        id + " has no townsperson entity");
            }
        });
    }

    /** Runs one dawn and names the specialist who moved in, or "nobody". */
    private static String dawn(MinecraftServer server, SettlementData data, SettlementData.Town town, long day) {
        List<String> before = town.settlement.people.stream().map(p -> p.specialist).toList();
        DailyTick.runDay(server, data, day);
        return town.settlement.people.stream().map((Townsperson p) -> p.specialist)
                .filter(s -> s != null && !before.contains(s)).findFirst().orElse("nobody");
    }
}
