package nekotune.minecraft.slashed.common;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nekotune.minecraft.slashed.common.core.content.registry.SlashedRegistriesHelper;
import nekotune.minecraft.slashed.common.core.network.SlashedNetworkRegistry;
import nekotune.minecraft.slashed.common.core.SlashedCommands;
import nekotune.minecraft.slashed.common.server.SlashedServer;
import nekotune.minecraft.platform_api.api.Platform;

public final class Slashed {
    public static final String MOD_ID = "slashed";
    public static final String MOD_NAME = "Slashed";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    public static void init() {
        SlashedRegistriesHelper.createDynamicRegistries();
        SlashedRegistriesHelper.registerAll();
        SlashedNetworkRegistry.registerPayloads();
        SlashedServer.init();

        // Register commands
        Platform.get().events().onRegisterCommandsEvent().subscribe(payload -> {
            SlashedCommands.register(payload.dispatcher(), payload.context());
        });

        MOD_LOADED.complete(null);
    }

    private Slashed() {
    }
}
