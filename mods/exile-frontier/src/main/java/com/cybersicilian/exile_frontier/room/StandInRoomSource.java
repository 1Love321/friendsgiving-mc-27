package com.cybersicilian.exile_frontier.room;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** The minimum room check: enclosed, door, light, bed, size. Replaced by Exile Core's scanner when it ships. */
public final class StandInRoomSource implements RoomSource {
    @Override
    public RoomCheck check(ServerLevel level, BlockPos inside) {
        RoomRules rules = RoomRules.DEFAULT;
        RoomScan.Result<BlockState> result = RoomScan.scan(new LevelRoomGrid(level),
                inside.getX(), inside.getY(), inside.getZ(), rules.maxVolume());
        var problems = rules.problems(result, LevelRoomGrid::isLight, LevelRoomGrid::isBed);
        int[] b = result.bounds();
        return new RoomCheck(problems.isEmpty(), problems, result.volume(), result.states(),
                new BlockPos(b[0], b[1], b[2]), new BlockPos(b[3], b[4], b[5]));
    }
}
