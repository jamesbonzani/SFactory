package com.kingcast25.sfactory.world;

import java.util.List;

/**
 * Moves power between the poles of a line, where each passes on only so much in a tick. The wires it uses form a tree
 * without loops, which {@code PowerPoleBlockEntity.share()} picks so that there is no stronger way between any two poles.
 */
public class PowerFlow {

    /** The pole each one is reached from, which always comes before it. The first has none. */
    private final int[] parent;
    public record Moved(long[] given, long[] got) {}

    /** What each can still pass on in this tick. */
    private final long[] room;

    public PowerFlow(List<Integer> parents, List<Long> capacities) {
        parent = parents.stream().mapToInt(Integer::intValue).toArray();
        room = capacities.stream().mapToLong(Long::longValue).toArray();
    }

    /** Whether the pole passes on all it can. */
    public boolean isSpent(int pole) { return room[pole] <= 0; }

    /**
     * Brings as much as it can of what the poles have to spare to those that lack some, over as few poles as possible.
     * Returns what each gave and what each got. One that has some to spare and lacks some (a battery is wired to it) can do both.
     */
    public Moved move(long[] spare, long[] lacking) {
        int n = parent.length;
        // up the tree: what each and those behind it have and lack, and what of that they can't settle among themselves
        long[] have = spare.clone(), want = lacking.clone(), offered = new long[n], asked = new long[n], met = new long[n];
        for (int i = n - 1; i >= 0; i--) {
            met[i] = Math.min(Math.min(have[i], want[i]), room[i]);
            offered[i] = Math.min(have[i] - met[i], room[i] - met[i]);
            asked[i] = Math.min(want[i] - met[i], room[i] - met[i]);
            if (i == 0) break;
            have[parent[i]] += offered[i];
            want[parent[i]] += asked[i];
        }
        // down again: each splits what it gives and gets between itself and those behind it, by how much they have and lack
        long[] given = new long[n], got = new long[n], gives = new long[n], gets = new long[n];
        for (int i = 0; i < n; i++) {
            long up = 0, down = 0;
            if (i > 0) {
                int from = parent[i];
                up = part(gives[from], offered[i], have[from]);
                down = part(gets[from], asked[i], want[from]);
                gives[from] -= up;
                have[from] -= offered[i];
                gets[from] -= down;
                want[from] -= asked[i];
            }
            room[i] -= met[i] + up + down;
            gives[i] = met[i] + up;
            gets[i] = met[i] + down;
            given[i] = part(gives[i], spare[i], have[i]);
            got[i] = part(gets[i], lacking[i], want[i]);
            gives[i] -= given[i];
            have[i] -= spare[i];
            gets[i] -= got[i];
            want[i] -= lacking[i];
        }
        return new Moved(given, got);
    }

    private static long part(long amount, long share, long of) { return share == of ? amount : (long) ((double) amount * share / of); }
}
