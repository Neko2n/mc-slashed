package dev.nekotune.critical_combat.client;

import java.util.function.Consumer;

import dev.nekotune.platform.client.ClientPlatform;
import dev.nekotune.platform.PlatformNetwork$Fabric;
import dev.nekotune.platform.PlatformNetwork$Fabric.PayloadHandler;
import dev.nekotune.platform.client.ClientPlatformHelper$Fabric;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class CriticalCombatClient$Fabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlatform.init(new ClientPlatformHelper$Fabric());
        PlatformNetwork$Fabric.get().onClientPayloadHandlerRegistered
                .subscribe(CriticalCombatClient$Fabric::registerPayload);
        CriticalCombatClient.init();
    }

    private static <T extends CustomPacketPayload> void registerPayload(final PayloadHandler<T> callback) {
        final Consumer<T> handler = callback.handler();
        ClientPlayNetworking.registerGlobalReceiver(callback.payload(),
                (payload, context) -> handler.accept(payload));
    }
}
