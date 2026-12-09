package dev.alienstoearth.paramax.pacing;

import dev.alienstoearth.paramax.config.ParaMaxConfig;

public final class PacingRuntime {

    private PacingRuntime() {
    }

    public static FramePacer createPacer() {
        DisplayRefresh displayRefresh = new DisplayRefresh();
        return new FramePacer(System::nanoTime, PacingRuntime::sleepNanos,
                PacingRuntime::spinUntil, () -> settings(displayRefresh));
    }

    private static FramePacer.Settings settings(DisplayRefresh displayRefresh) {
        ParaMaxConfig config = ParaMaxConfig.get();
        return new FramePacer.Settings(config.framePacing, displayRefresh.get());
    }

    private static void sleepNanos(long nanos) {
        if (nanos <= 0L) {
            return;
        }
        try {
            Thread.sleep(nanos / 1_000_000L, (int) (nanos % 1_000_000L));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void spinUntil(long deadlineNanos) {
        while (!Thread.currentThread().isInterrupted() && System.nanoTime() < deadlineNanos) {
            Thread.onSpinWait();
        }
    }
}
