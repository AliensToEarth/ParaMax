package dev.alienstoearth.paramax.pacing;

final class FrameSampleWindow {

    static final int CAPACITY = 512;

    static final long WINDOW_NANOS = 1_000_000_000L;

    private final long[] sampleNanos = new long[CAPACITY];
    private final long[] sampleTimes = new long[CAPACITY];
    private final boolean[] tickedFrames = new boolean[CAPACITY];

    private int oldestSlot;
    private int storedSamples;

    void record(long nowNanos, long durationNanos, boolean frameTicked) {
        if (storedSamples == CAPACITY) {
            dropOldest();
        }
        int slot = oldestSlot + storedSamples;
        if (slot >= CAPACITY) {
            slot -= CAPACITY;
        }
        sampleNanos[slot] = durationNanos;
        sampleTimes[slot] = nowNanos;
        tickedFrames[slot] = frameTicked;
        storedSamples++;
        dropExpired(nowNanos);
    }

    int collect(long[] destination, long nowNanos, boolean renderOnly) {
        long cutoff = nowNanos - WINDOW_NANOS;
        int written = 0;
        for (int offset = 0; offset < storedSamples; offset++) {
            int slot = oldestSlot + offset;
            if (slot >= CAPACITY) {
                slot -= CAPACITY;
            }
            if (sampleTimes[slot] < cutoff) {
                continue;
            }
            if (renderOnly && tickedFrames[slot]) {
                continue;
            }
            destination[written] = sampleNanos[slot];
            written++;
        }
        return written;
    }

    int size() {
        return storedSamples;
    }

    private void dropExpired(long nowNanos) {
        long cutoff = nowNanos - WINDOW_NANOS;
        while (storedSamples > 0 && sampleTimes[oldestSlot] < cutoff) {
            dropOldest();
        }
    }

    private void dropOldest() {
        oldestSlot++;
        if (oldestSlot == CAPACITY) {
            oldestSlot = 0;
        }
        storedSamples--;
    }
}
