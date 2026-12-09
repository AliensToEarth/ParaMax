package dev.alienstoearth.paramax.mixin;

import dev.alienstoearth.paramax.ParaMaxState;
import dev.alienstoearth.paramax.config.ParaMaxConfig;
import dev.alienstoearth.paramax.governor.PerformanceGovernor;
import dev.alienstoearth.paramax.pacing.FramePacer;
import dev.alienstoearth.paramax.pacing.PacingRuntime;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MinecraftClient.class, priority = 1100)
public abstract class FramePacingMixin {

    @Unique
    private FramePacer paramax$pacer;

    @Unique
    private long paramax$lastTicksSeen;

    @Inject(method = "render", at = @At("HEAD"))
    private void paramax$pace(boolean tick, CallbackInfo ci) {
        ParaMaxState.frames++;

        FramePacer pacer = paramax$pacer;
        if (pacer == null) {
            pacer = PacingRuntime.createPacer();
            paramax$pacer = pacer;
        }

        ParaMaxConfig cfg = ParaMaxConfig.get();
        MinecraftClient client = (MinecraftClient) (Object) this;

        boolean suspended = !cfg.enabled
                || client.world == null
                || !client.isWindowFocused()
                || (client.currentScreen != null && client.isPaused());

        long ticksNow = ParaMaxState.clientTicks.get();
        boolean previousFrameHadTick = ticksNow != paramax$lastTicksSeen;
        paramax$lastTicksSeen = ticksNow;

        pacer.frameStart(System.nanoTime(), previousFrameHadTick, suspended);

        long work = pacer.lastFrameWorkNanos();
        if (work > 0L) {
            PerformanceGovernor.recordFrame(work);
        }
    }
}
