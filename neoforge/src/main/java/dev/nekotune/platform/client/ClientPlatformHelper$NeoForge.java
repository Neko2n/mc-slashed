package dev.nekotune.platform.client;

import dev.nekotune.platform.client.ClientPlatform.IClientPlatformHelper;

public final class ClientPlatformHelper$NeoForge implements IClientPlatformHelper {

    @Override
    public ClientPlatformEvents events() {
        return ClientPlatformEvents$NeoForge.get();
    }
}
