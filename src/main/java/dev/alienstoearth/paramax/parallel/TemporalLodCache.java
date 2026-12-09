package dev.alienstoearth.paramax.parallel;

import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;

public final class TemporalLodCache {

    private static final FrameSweptCache<Entity, EntityRenderState> CACHE = new FrameSweptCache<>();

    private TemporalLodCache() {
    }

    public static FrameSweptCache.Entry<EntityRenderState> get(Entity entity, long frame) {
        return CACHE.get(entity, frame);
    }

    public static void put(Entity entity, EntityRenderState state, long frame) {
        CACHE.put(entity, state, frame);
    }

    public static void clear() {
        CACHE.clear();
    }

    public static boolean isEmpty() {
        return CACHE.isEmpty();
    }
}
