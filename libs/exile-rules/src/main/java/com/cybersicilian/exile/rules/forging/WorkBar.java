package com.cybersicilian.exile.rules.forging;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * The work bar: a piece on the anvil has a work value (it starts at 0) and a target set by the part being made. Each
 * strike moves the value by its {@link ForgeMove#delta()}, clamped to {@code [0, MAX]}. The piece is done when the
 * value sits on the target and the last strike was the part's finishing move (a blade is drawn out last, a pick head
 * punched). How efficiently the target was reached sets the quality ({@link ForgeQuality}).
 */
public final class WorkBar {
    public static final int MAX = 150;
    /** Targets fall in this range, so no part is a one-strike job. */
    public static final int TARGET_MIN = 40;
    public static final int TARGET_MAX = 110;

    private WorkBar() {
    }

    /** The value after a move. */
    public static int apply(int value, ForgeMove move) {
        return Math.max(0, Math.min(MAX, value + move.delta()));
    }

    /** Whether a piece at {@code value}, last struck with {@code last}, is finished. */
    public static boolean done(int value, int target, ForgeMove last, ForgeMove finish) {
        return value == target && last == finish;
    }

    /**
     * A target for a piece, spread over {@code [TARGET_MIN, TARGET_MAX]} by a seed (the world position and the part),
     * so the same anvil and part always ask the same and two anvils differ.
     */
    public static int target(long seed) {
        long mixed = seed * 0x9E3779B97F4A7C15L;
        mixed ^= mixed >>> 31;
        int span = TARGET_MAX - TARGET_MIN + 1;
        return TARGET_MIN + (int) Math.floorMod(mixed, (long) span);
    }

    /**
     * The fewest strikes from {@code start} to a finished piece: reach {@code target} with {@code finish} as the last
     * move. Breadth-first over the bar's values; -1 when it can't be done (never, with the standard moves).
     */
    public static int minMoves(int start, int target, ForgeMove finish) {
        int before = target - finish.delta();
        if (before < 0 || before > MAX || apply(before, finish) != target) {
            return -1;
        }
        int[] dist = distancesFrom(start);
        return dist[before] < 0 ? -1 : dist[before] + 1;
    }

    /** The strikes that finish a piece in {@link #minMoves} strikes, in order (for tests and hints). */
    public static ForgeMove[] bestPath(int start, int target, ForgeMove finish) {
        int before = target - finish.delta();
        if (minMoves(start, target, finish) < 0) {
            return new ForgeMove[0];
        }
        int[] dist = distancesFrom(start);
        ForgeMove[] path = new ForgeMove[dist[before] + 1];
        path[path.length - 1] = finish;
        int at = before;
        for (int i = dist[before] - 1; i >= 0; i--) {
            at = stepBack(dist, at, i, path);
        }
        return path;
    }

    /** One step back along a shortest path: a value at distance {@code i} that one move takes to {@code at}. */
    private static int stepBack(int[] dist, int at, int i, ForgeMove[] path) {
        for (int from = 0; from <= MAX; from++) {
            if (dist[from] != i) {
                continue;
            }
            for (ForgeMove move : ForgeMove.values()) {
                if (apply(from, move) == at) {
                    path[i] = move;
                    return from;
                }
            }
        }
        throw new IllegalStateException("no predecessor at distance " + i);
    }

    private static int[] distancesFrom(int start) {
        int[] dist = new int[MAX + 1];
        Arrays.fill(dist, -1);
        Deque<Integer> queue = new ArrayDeque<>();
        dist[start] = 0;
        queue.add(start);
        while (!queue.isEmpty()) {
            int at = queue.poll();
            for (ForgeMove move : ForgeMove.values()) {
                int next = apply(at, move);
                if (dist[next] < 0) {
                    dist[next] = dist[at] + 1;
                    queue.add(next);
                }
            }
        }
        return dist;
    }
}
