package dev.alienstoearth.paramax.pacing;

import java.util.function.Supplier;

public final class FramePacer {

    public interface Clock {
        long nanoTime();
    }

    public interface Sleeper {
        void sleepNanos(long nanos);
    }

    public interface Spinner {
        void spinUntil(long deadlineNanos);
    }

    public record Settings(boolean pacingEnabled, int refreshHz) {
    }

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private static final double WORK_EMA_ALPHA = 0.1;

    private final Supplier<Settings> settings;

    private final FrameSampleWindow window = new FrameSampleWindow();
    private final FrameBudgetEstimator budgetEstimator = new FrameBudgetEstimator(window);
    private final FrameBudgetTarget budgetTarget = new FrameBudgetTarget();
    private final FrameDeadlinePacer deadlinePacer;

    private long previousStartNanos;
    private long nextSlotNanos;
    private long lastFrameWorkNanos = -1L;
    private long lastAppliedTargetNanos;
    private double frameWorkEma;

    public FramePacer(Clock clock, Sleeper sleeper, Spinner spinner, Supplier<Settings> settings) {
        this.settings = settings;
        this.deadlinePacer = new FrameDeadlinePacer(clock, sleeper, spinner);
    }

    public void frameStart(long nowNanos, boolean previousFrameHadTick, boolean suspended) {
        lastFrameWorkNanos = -1L;
        lastAppliedTargetNanos = 0L;

        if (suspended) {
            resync();
            return;
        }

        observePreviousFrame(nowNanos, previousFrameHadTick);

        Settings current = settings.get();
        if (!current.pacingEnabled() || window.size() < FrameBudgetEstimator.MINIMUM_SAMPLES) {
            previousStartNanos = nowNanos;
            nextSlotNanos = 0L;
            return;
        }

        long candidateNanos = budgetEstimator.estimate(nowNanos);
        if (candidateNanos <= 0L) {
            previousStartNanos = nowNanos;
            return;
        }

        budgetTarget.update(budgetTarget.snapToRefresh(candidateNanos, current.refreshHz()));
        long targetNanos = budgetTarget.value();
        if (targetNanos <= 0L) {
            previousStartNanos = nowNanos;
            return;
        }

        if (nextSlotNanos == 0L || Math.abs(nowNanos - nextSlotNanos) > 2L * targetNanos) {
            nextSlotNanos = nowNanos;
        }

        long deadlineNanos = nextSlotNanos;
        if (deadlineNanos - nowNanos >= FrameDeadlinePacer.MINIMUM_WAIT_NANOS) {
            previousStartNanos = deadlinePacer.paceUntil(deadlineNanos);
        } else {
            previousStartNanos = nowNanos;
        }

        nextSlotNanos = deadlineNanos + targetNanos;
        lastAppliedTargetNanos = targetNanos;
    }

    public long lastFrameWorkNanos() {
        return lastFrameWorkNanos;
    }

    public long lastFrameStartNanos() {
        return previousStartNanos;
    }

    public long capacityFps() {
        return frameWorkEma <= 0.0 ? 0L : Math.round(NANOS_PER_SECOND / frameWorkEma);
    }

    public long targetNanos() {
        return budgetTarget.value();
    }

    public long lastAppliedTargetNanos() {
        return lastAppliedTargetNanos;
    }

    public long pacedFrames() {
        return deadlinePacer.pacedFrames();
    }

    public long missedDeadlines() {
        return deadlinePacer.missedDeadlines();
    }

    public int sampleCount() {
        return window.size();
    }

    private void observePreviousFrame(long nowNanos, boolean previousFrameHadTick) {
        if (previousStartNanos == 0L) {
            return;
        }
        long sampleNanos = nowNanos - previousStartNanos;
        if (sampleNanos <= 0L) {
            return;
        }
        if (sampleNanos >= FrameSampleWindow.WINDOW_NANOS) {
            resync();
            return;
        }
        window.record(nowNanos, sampleNanos, previousFrameHadTick);
        lastFrameWorkNanos = sampleNanos;
        frameWorkEma = frameWorkEma <= 0.0
                ? sampleNanos
                : frameWorkEma * (1.0 - WORK_EMA_ALPHA) + sampleNanos * WORK_EMA_ALPHA;
    }

    private void resync() {
        previousStartNanos = 0L;
        nextSlotNanos = 0L;
    }
}
