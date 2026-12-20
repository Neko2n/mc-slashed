package dev.nekotune.slashed.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import javax.annotation.Nullable;

import dev.nekotune.slashed.client.definition.SlashParticle;
import dev.nekotune.slashed.client.network.SlashedClientNetworkHandler;
import dev.nekotune.slashed.client.sounds.HeavyAttackChargeSounds;
import dev.nekotune.slashed.mixin.minecraft.client.MinecraftMixin;
import dev.nekotune.persistent_destruction.client.PersistentDestructionClient;
import dev.nekotune.platform.client.ClientPlatform;
import dev.nekotune.platform.client.ClientPlatformEvents.RegisterParticleProvidersEvent$Payload;
import dev.nekotune.slashed.common.SlashedConfig;
import dev.nekotune.slashed.common.core.content.registry.SlashedParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class SlashedClient {

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    public static void init() {
        PersistentDestructionClient.init();

        SlashedClientNetworkHandler.registerPayloadHandlers();

        // Register particle providers
        ClientPlatform.get().events().onRegisterParticleProvidersEvent()
                .subscribe(SlashedClient::registerParticleProviders);

        MOD_LOADED.complete(null);
    }

    /**
     * @see MinecraftMixin#slashed$tickClient
     */
    public static void tick(final Minecraft minecraft) {
        if (SlashedConfig.HEAVY_CHARGE_SOUNDS.get()) {
            final @Nullable LocalPlayer player = minecraft.player;
            if (player != null)
                HeavyAttackChargeSounds.tick(player);
        }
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
