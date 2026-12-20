package dev.nekotune.persistent_destruction.common.core.network;

import dev.nekotune.persistent_destruction.common.server.service.implementation.PDBlockDestructionService.BlockDestructionBroadcastPayload;
import dev.nekotune.platform.Platform;
import dev.nekotune.platform.PlatformNetwork;

public final class PDNetworkRegistry {

    public static void registerPayloads() {
        final PlatformNetwork network = Platform.get().network();

        network.register$S2C(BlockDestructionBroadcastPayload.TYPE, BlockDestructionBroadcastPayload.STREAM_CODEC);
    }

    private PDNetworkRegistry() {
    }
}
