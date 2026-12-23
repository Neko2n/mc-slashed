package dev.nekotune.slashed.common.server;

import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.server.network.SlashedServerNetworkHandler;
import dev.nekotune.slashed.common.server.service.implementation.SlashedBlockDestructionService;
import dev.nekotune.persistent_destruction.api.PersistentDestructionServerAPI;
import dev.nekotune.platform_api.api.Platform;

public interface SlashedServer {

    public static void init() {
        SlashedServerNetworkHandler.registerPayloadHandlers();

        // Hook up server-to-client replication of weapon type mappings
        Platform.get().events().onDatapackSyncEvent().subscribe(payload -> {
            SlashedItem_.syncToClient(payload.player());
        });

        Platform.get().events().onRegisterReloadListenersEvent().subscribe(payload -> {
            payload.registrar().register(WeaponDataManager.ID, WeaponDataManager::new);
        });

        // Configure the persistent destruction API
        PersistentDestructionServerAPI.useDestructionService(Slashed.MOD_ID, SlashedBlockDestructionService::new);
    }
}
