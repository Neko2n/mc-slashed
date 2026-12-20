package dev.nekotune.persistent_destruction.client;

import dev.nekotune.persistent_destruction.client.network.PDClientNetworkHandler;

public final class PersistentDestructionClient {

    public static void init() {
        PDClientNetworkHandler.registerPayloadHandlers();
    }

    private PersistentDestructionClient() {
    }
}
