package nekotune.minecraft.slashed.common.server;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.WeaponTypeMappings;
import nekotune.minecraft.slashed.common.core.network.payload.WeaponTypeMappingsBroadcastPayload;
import nekotune.minecraft.slashed.common.server.definition.WeaponTypeMappingsReloadListener;
import nekotune.minecraft.slashed.common.server.network.SlashedServerNetworkHandler;
import nekotune.minecraft.slashed.common.server.service.implementation.SlashedBlockDestructionService;
import nekotune.minecraft.cracked_api.api.CrackedServerAPI;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformEvents.DatapackSyncEvent;
import nekotune.minecraft.platform_api.common.core.IPlatformEvents.RegisterServerReloadListenersEvent;

public interface SlashedServer {

    public static void init() {
        SlashedServerNetworkHandler.registerPayloadHandlers();

        // Hook up server-to-client replication of weapon type mappings
        Platform.get().events().subscribe((final DatapackSyncEvent event) -> {
                final WeaponTypeMappingsBroadcastPayload payload = new WeaponTypeMappingsBroadcastPayload(
                        WeaponTypeMappings.getLoadedMappings());
                Platform.get().network().sendToClient(event.player(), payload);
        });

        Platform.get().events().subscribe((final RegisterServerReloadListenersEvent event) -> {
            event.registrar().register(WeaponTypeMappingsReloadListener.ID, WeaponTypeMappingsReloadListener::new);
        });

        // Configure the persistent destruction API
        CrackedServerAPI.useDestructionService(Slashed.MOD_ID, SlashedBlockDestructionService::new);
    }
}
