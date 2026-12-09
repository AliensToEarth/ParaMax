package dev.alienstoearth.paramax.pacing;

final class FrameDeadlinePacer {

    static final long MINIMUM_WAIT_NANOS = 1_000_000L;

    private static final long MINIMUM_SPIN_TAIL_NANOS = 150_000L;

    private static final long MAXIMUM_SPIN_TAIL_NANOS = 1_500_000L;

    private static final double OVERSHOOT_ALPHA = 0.125;

    private static final long MISS_TOLERANCE_NANOS = 500_000L;

    private final FramePacer.Clock clock;
    private final FramePacer.Sleeper sleeper;
    private final FramePacer.Spinner spinner;

    private double overshootEma = MINIMUM_SPIN_TAIL_NANOS;
    private long pacedFrames;
    private long missedDeadlines;

    FrameDeadlinePacer(FramePacer.Clock clock, FramePacer.Sleeper sleeper, FramePacer.Spinner spinner) {
        this.clock = clock;
        this.sleeper = sleeper;
        this.spinner = spinner;
    }

    long paceUntil(long deadlineNanos) {
        long nowNanos = clock.nanoTime();
        long waitNanos = deadlineNanos - nowNanos;
        if (waitNanos <= 0L) {
            return nowNanos;
        }

        long sleepNanos = waitNanos - spinTailNanos();
        if (sleepNanos > 0L) {
            long sleepStartNanos = clock.nanoTime();
            sleeper.sleepNanos(sleepNanos);
            updateOvershoot(clock.nanoTime() - sleepStartNanos - sleepNanos);
        }

        spinner.spinUntil(deadlineNanos);

        long actualStartNanos = clock.nanoTime();
        if (actualStartNanos - deadlineNanos > MISS_TOLERANCE_NANOS) {
            missedDeadlines++;
        }
        pacedFrames++;
        return actualStartNanos;
    }

    long pacedFrames() {
        return pacedFrames;
    }

    long missedDeadlines() {
        return missedDeadlines;
    }

    private void updateOvershoot(long overshootNanos) {
        double clampedOvershoot = Math.max(0L, overshootNanos);
        overshootEma = overshootEma * (1.0 - OVERSHOOT_ALPHA) + clampedOvershoot * OVERSHOOT_ALPHA;
    }

    private long spinTailNanos() {
        long tailNanos = Math.round(overshootEma) + MINIMUM_SPIN_TAIL_NANOS;
        return Math.max(MINIMUM_SPIN_TAIL_NANOS, Math.min(MAXIMUM_SPIN_TAIL_NANOS, tailNanos));
    }
}
