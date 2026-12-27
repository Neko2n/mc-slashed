package nekotune.minecraft.slashed.common.server;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.server.network.SlashedServerNetworkHandler;
import nekotune.minecraft.slashed.common.server.service.implementation.SlashedBlockDestructionService;
import nekotune.minecraft.persistent_destruction.api.PersistentDestructionServerAPI;
import nekotune.minecraft.platform_api.api.Platform;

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
