package nekotune.minecraft.slashed.client.network;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.network.payload.MappingsBroadcastPayload;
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
