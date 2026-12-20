package dev.nxy.client.util;

import java.util.ArrayDeque;

public final class Cps {
    private static final ArrayDeque<Long> L = new ArrayDeque<>(), R = new ArrayDeque<>();

    private Cps() {}

    public static void update(Input in, boolean active) {
        long now = System.currentTimeMillis();
        if (active) {
            if (in.mousePressed(0)) L.add(now);
            if (in.mousePressed(1)) R.add(now);
        }
        while (!L.isEmpty() && now - L.peekFirst() > 1000) L.pollFirst();
        while (!R.isEmpty() && now - R.peekFirst() > 1000) R.pollFirst();
    }

    public static int left() { return L.size(); }
    public static int right() { return R.size(); }
}
