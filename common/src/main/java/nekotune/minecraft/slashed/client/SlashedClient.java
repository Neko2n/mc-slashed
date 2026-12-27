package nekotune.minecraft.slashed.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import nekotune.minecraft.slashed.client.definition.SlashParticle;
import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler;
import nekotune.minecraft.platform_api.api.ClientPlatform;
import nekotune.minecraft.platform_api.client.IClientPlatformEvents.RegisterParticleProvidersEvent$Payload;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedParticleTypes;

public final class SlashedClient {

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    public static void init() {
        SlashedClientNetworkHandler.registerPayloadHandlers();

        // Register particle providers
        ClientPlatform.get().events().onRegisterParticleProvidersEvent()
                .subscribe(SlashedClient::registerParticleProviders);

        MOD_LOADED.complete(null);
    }

    private static void registerParticleProviders(final RegisterParticleProvidersEvent$Payload payload) {
        payload.register(SlashedParticleTypes.SMALL_SLASH.get(),
                sprites -> new SlashParticle.Provider(sprites, 0.4f, 4));
        payload.register(SlashedParticleTypes.SLASH.get(),
                sprites -> new SlashParticle.Provider(sprites, 0.4f, 4));
        payload.register(SlashedParticleTypes.SPEAR_STAB.get(),
                sprites -> new SlashParticle.Provider(sprites, 0.4f, 4));
    }

    private SlashedClient() {
    }
}
