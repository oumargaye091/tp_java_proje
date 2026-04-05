package service;

import java.util.concurrent.atomic.AtomicLong;

public final class IdGenerator {
    private static final AtomicLong SEQUENCE = new AtomicLong(0);

    private IdGenerator() {
    }

    public static void synchronizeWith(long currentMaxId) {
        SEQUENCE.updateAndGet(existing -> Math.max(existing, currentMaxId));
    }

    public static long nextId() {
        return SEQUENCE.incrementAndGet();
    }
}
