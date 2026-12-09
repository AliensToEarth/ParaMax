package dev.alienstoearth.paramax.parallel;

import java.util.IdentityHashMap;
import java.util.Map;

public final class FrameSweptCache<Key, Value> {

    static final long SWEEP_INTERVAL_FRAMES = 600;

    static final long STALE_AGE_FRAMES = 120;

    public static final class Entry<Value> {

        public Value value;

        public long lastUpdateFrame;

        public long lastTouchedFrame;
    }

    private final Map<Key, Entry<Value>> entries = new IdentityHashMap<>();

    private long lastSweepFrame;

    Entry<Value> get(Key key, long frame) {
        sweepIfDue(frame);
        Entry<Value> entry = entries.get(key);
        if (entry != null) {
            entry.lastTouchedFrame = frame;
        }
        return entry;
    }

    void put(Key key, Value value, long frame) {
        Entry<Value> entry = new Entry<>();
        entry.value = value;
        entry.lastUpdateFrame = frame;
        entry.lastTouchedFrame = frame;
        entries.put(key, entry);
    }

    void clear() {
        entries.clear();
    }

    boolean isEmpty() {
        return entries.isEmpty();
    }

    private void sweepIfDue(long frame) {
        if (frame - lastSweepFrame < SWEEP_INTERVAL_FRAMES) {
            return;
        }
        lastSweepFrame = frame;
        entries.values().removeIf(entry -> frame - entry.lastTouchedFrame > STALE_AGE_FRAMES);
    }
}
