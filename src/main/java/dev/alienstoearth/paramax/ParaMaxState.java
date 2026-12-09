package dev.alienstoearth.paramax;

import java.util.concurrent.atomic.AtomicLong;

public final class ParaMaxState {

    public static final AtomicLong clientTicks = new AtomicLong();

    public static long frames;

    private ParaMaxState() {
    }
}
