package dev.alienstoearth.paramax.pacing;

import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import net.minecraft.client.Minecraft;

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
            Minecraft client = Minecraft.getInstance();
            if (client == null) {
                return 0;
            }
            Monitor monitor = client.getWindow().findBestMonitor();
            if (monitor == null) {
                return 0;
            }
            VideoMode mode = monitor.getCurrentMode();
            if (mode == null) {
                return 0;
            }
            return Math.round(mode.getRefreshRate());
        } catch (RuntimeException ignored) {
            return 0;
        }
    }
}
