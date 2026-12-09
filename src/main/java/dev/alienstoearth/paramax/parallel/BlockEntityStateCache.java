package dev.alienstoearth.paramax.parallel;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;

public final class BlockEntityStateCache {

    private static final FrameSweptCache<BlockEntity, BlockEntityRenderState> CACHE =
            new FrameSweptCache<>();

    private BlockEntityStateCache() {
    }

    public static BlockEntityRenderState get(BlockEntity blockEntity, long frame) {
        FrameSweptCache.Entry<BlockEntityRenderState> entry = CACHE.get(blockEntity, frame);
        return entry == null ? null : entry.value;
    }

    public static void put(BlockEntity blockEntity, BlockEntityRenderState state, long frame) {
        CACHE.put(blockEntity, state, frame);
    }

    public static void clear() {
        CACHE.clear();
    }

    public static boolean isEmpty() {
        return CACHE.isEmpty();
    }
}
