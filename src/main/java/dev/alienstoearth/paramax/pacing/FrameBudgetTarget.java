package dev.alienstoearth.paramax.pacing;

final class FrameBudgetTarget {

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private static final double HYSTERESIS_FRACTION = 0.02;

    private static final long HYSTERESIS_FLOOR_NANOS = 250_000L;

    private static final double MAXIMUM_STEP_FRACTION = 0.10;

    private static final double SNAP_TOLERANCE = 0.05;

    private long targetNanos;

    void update(long candidateNanos) {
        if (targetNanos <= 0L) {
            targetNanos = candidateNanos;
            return;
        }
        long difference = candidateNanos - targetNanos;
        long hysteresis = Math.max(HYSTERESIS_FLOOR_NANOS,
                Math.round(targetNanos * HYSTERESIS_FRACTION));
        if (Math.abs(difference) <= hysteresis) {
            return;
        }
        long maximumStep = Math.max(1L, Math.round(targetNanos * MAXIMUM_STEP_FRACTION));
        targetNanos += Math.max(-maximumStep, Math.min(maximumStep, difference));
    }

    long snapToRefresh(long candidateNanos, int refreshHz) {
        if (refreshHz <= 0) {
            return candidateNanos;
        }
        double slots = (double) refreshHz * candidateNanos / NANOS_PER_SECOND;
        long divisor = Math.max(1L, Math.round(slots));
        double snapped = (double) NANOS_PER_SECOND * divisor / refreshHz;
        if (Math.abs(snapped - candidateNanos) <= candidateNanos * SNAP_TOLERANCE) {
            return Math.round(snapped);
        }
        return candidateNanos;
    }

    long value() {
        return targetNanos;
    }
}
