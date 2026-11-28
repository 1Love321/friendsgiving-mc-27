package com.cybersicilian.exile_frontier.room;

/**
 * The world as the room scan sees it: each position is open space, a wall or a door, and may hold a state
 * (a block) that rules check for, such as a bed or a light.
 */
public interface RoomGrid<S> {
    enum Cell { OPEN, WALL, DOOR }

    Cell cellAt(int x, int y, int z);

    /** The thing at this position that rules may look for, or null for empty air. */
    S stateAt(int x, int y, int z);
}
