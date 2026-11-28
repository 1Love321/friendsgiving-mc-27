package com.cybersicilian.exile_frontier.room;

import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Where Frontier gets rooms from. Exile Core's room scanner will implement this (it adds room value and type);
 * until then {@link StandInRoomSource} does the minimum checks.
 */
public interface RoomSource {
    RoomCheck check(ServerLevel level, BlockPos inside);

    /** The active source. Exile Core's compat swaps this when it loads. */
    final class Active {
        private static RoomSource source = new StandInRoomSource();

        private Active() {
        }

        public static RoomSource get() {
            return source;
        }

        public static void set(RoomSource newSource) {
            source = newSource;
        }
    }

    /**
     * @param valid    true when the room passes every rule
     * @param problems translation-key suffixes for each failed rule (empty when valid)
     * @param volume   open blocks inside
     * @param states   blocks found inside the room or in its walls
     * @param min      interior corner, lowest x/y/z
     * @param max      interior corner, highest x/y/z
     */
    record RoomCheck(boolean valid, List<String> problems, int volume, Set<BlockState> states, BlockPos min, BlockPos max) {
        public boolean contains(BlockPos pos) {
            return pos.getX() >= min.getX() && pos.getY() >= min.getY() && pos.getZ() >= min.getZ()
                    && pos.getX() <= max.getX() && pos.getY() <= max.getY() && pos.getZ() <= max.getZ();
        }
    }
}
