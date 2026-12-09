package dev.alienstoearth.paramax.pacing;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Monitor;
import net.minecraft.client.util.VideoMode;

public final class DisplayRefresh {

    private static final long CACHE_NANOS = 5_000_000_000L;

    private int cachedRefreshHz;

    private long queriedAtNanos;

    public int get() {
        long nowNanos = System.nanoTime();
        if (nowNanos - queriedAtNanos > CACHE_NANOS) {
            queriedAtNanos = nowNanos;
            cachedRefreshHz = query();
        }
        return cachedRefreshHz;
    }

    private int query() {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null) {
                return 0;
            }
            Monitor monitor = client.getWindow().getMonitor();
            if (monitor == null) {
                return 0;
            }
            VideoMode mode = monitor.getCurrentVideoMode();
            if (mode == null) {
                return 0;
            }
            return Math.round(mode.getRefreshRate());
        } catch (RuntimeException ignored) {
            return 0;
        }
    }
}
