package com.cybersicilian.exile_core.command;

import com.cybersicilian.exile.rules.HomeScore;
import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.RoomScan;
import com.cybersicilian.exile_core.api.RoomSummary;
import com.cybersicilian.exile_core.data.ExileXp;
import com.cybersicilian.exile_core.data.PlayerData;
import com.cybersicilian.exile_core.world.LevelBlockGrid;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /exile stats} and {@code /exile scanroom}: the first slice's way to see the rules working before the
 * skill book and HUD exist (#5).
 */
public final class ExileCommand {
    private ExileCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("exile")
                .then(Commands.literal("stats").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    for (String line : ExileXp.of(player).summaryLines()) {
                        ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                    }
                    return 1;
                }))
                .then(Commands.literal("scanroom").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    BlockPos at = player.blockPosition();
                    RoomScan.Room room = RoomScan.scan(new LevelBlockGrid(player.level()),
                            new Pos(at.getX(), at.getY(), at.getZ()), RoomScan.DEFAULT_MAX_VOLUME);
                    double score = HomeScore.roomScore(room, 0);
                    RoomSummary summary = RoomSummary.of(room, score);
                    PlayerData data = ExileXp.of(player);
                    if (score > 0) data.recordRoom(at.asLong(), score);
                    String verdict = !room.enclosed() ? "Not enclosed (outdoors or too big)"
                            : score > 0 ? String.format("Room scores %.1f", score)
                            : "Not a valid room: it needs a door, light or a window, and a bed or seat";
                    ctx.getSource().sendSuccess(() -> Component.literal(verdict), false);
                    ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                            "Volume %d, floor %d, doors %d, windows %d, lights %d, furniture %s",
                            summary.volume(), summary.floorArea(), summary.doors(), summary.windows(),
                            summary.lights(), summary.categories())), false);
                    ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                            "Home x%.2f, total XP multiplier x%.2f", data.homeMultiplier(), data.multiplier())), false);
                    return 1;
                })));
    }
}
