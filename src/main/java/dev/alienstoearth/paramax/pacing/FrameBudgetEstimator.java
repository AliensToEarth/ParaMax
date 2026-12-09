package dev.alienstoearth.paramax.pacing;

import java.util.Arrays;

final class FrameBudgetEstimator {

    static final int MINIMUM_SAMPLES = 24;

    private static final double PERCENTILE = 0.85;

    private static final double SPIKE_MEDIAN_FACTOR = 2.5;

    private final FrameSampleWindow window;

    private final long[] collectedNanos = new long[FrameSampleWindow.CAPACITY];

    FrameBudgetEstimator(FrameSampleWindow window) {
        this.window = window;
    }

    long estimate(long nowNanos) {
        int collected = window.collect(collectedNanos, nowNanos, true);
        if (collected < MINIMUM_SAMPLES) {
            collected = window.collect(collectedNanos, nowNanos, false);
        }
        if (collected < MINIMUM_SAMPLES) {
            return 0L;
        }
        Arrays.sort(collectedNanos, 0, collected);
        long median = collectedNanos[collected >>> 1];
        long spikeCeiling = Math.round(median * SPIKE_MEDIAN_FACTOR);
        int trimmed = collected;
        while (trimmed > 0 && collectedNanos[trimmed - 1] > spikeCeiling) {
            trimmed--;
        }
        if (trimmed < MINIMUM_SAMPLES) {
            trimmed = collected;
        }
        int index = (int) (trimmed * PERCENTILE);
        if (index >= trimmed) {
            index = trimmed - 1;
        }
        return collectedNanos[index];
    }
}
