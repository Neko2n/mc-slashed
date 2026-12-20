package dev.nekotune.slashed.client.network;

import javax.annotation.Nullable;

import dev.nekotune.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.core.extension.SlashedItem_.MappingsBroadcastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;

public final class MappingsBroadcastPayloadHandler implements PayloadHandler<MappingsBroadcastPayload> {

    @Override
    public void accept(final MappingsBroadcastPayload payload) {
        Slashed.LOG.debug("Received WeaponCapability mappings payload: {}", payload.mappings());
        final @Nullable ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            final RegistryAccess registries = level.registryAccess();
            SlashedItem_.setMappings(payload.mappings(), registries);
        }
    }
}
