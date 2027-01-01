package nekotune.minecraft.slashed.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import nekotune.minecraft.slashed.client.bridge.ClientBridgeHandlers;
import nekotune.minecraft.slashed.client.definition.ArmPoseAnimationsReloadListener;
import nekotune.minecraft.slashed.client.definition.SwingParticle;
import nekotune.minecraft.slashed.client.definition.WeaponTypeModelsReloadListener;
import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler;
import nekotune.minecraft.platform_api.api.ClientPlatform;
import nekotune.minecraft.platform_api.client.IClientPlatformEvents.RegisterClientReloadListenersEvent;
import nekotune.minecraft.platform_api.client.IClientPlatformEvents.RegisterParticleProvidersEvent;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedParticleTypes;

public final class SlashedClient {

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    public static void init() {
        SlashedClientNetworkHandler.registerPayloadHandlers();

        ClientPlatform.get().events().subscribe(SlashedClient::registerParticleProviders);
        ClientPlatform.get().events().subscribe(SlashedClient::registerClientReloadListeners);

        ClientBridgeHandlers.subscribeAll();

        MOD_LOADED.complete(null);
    }

    private static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
        event.register(SlashedParticleTypes.SMALL_SLASH.get(),
                sprites -> new SwingParticle.Provider(sprites, 0.4f, 4));
        event.register(SlashedParticleTypes.SLASH.get(),
                sprites -> new SwingParticle.Provider(sprites, 0.4f, 4));
        event.register(SlashedParticleTypes.SPEAR_STAB.get(),
                sprites -> new SwingParticle.Provider(sprites, 0.4f, 4));
    }

    private static void registerClientReloadListeners(final RegisterClientReloadListenersEvent event) {
        event.registrar().register(ArmPoseAnimationsReloadListener.ID, new ArmPoseAnimationsReloadListener());
        event.registrar().register(WeaponTypeModelsReloadListener.ID, new WeaponTypeModelsReloadListener());
    }

    private SlashedClient() {
    }
}
