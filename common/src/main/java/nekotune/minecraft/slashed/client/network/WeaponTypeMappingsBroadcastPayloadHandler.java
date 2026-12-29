package nekotune.minecraft.slashed.client.network;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.WeaponTypeMappings;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.network.payload.WeaponTypeMappingsBroadcastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.RegistryAccess;

// I'm the lebron of naming classes
public final class WeaponTypeMappingsBroadcastPayloadHandler implements PayloadHandler<WeaponTypeMappingsBroadcastPayload> {

    @Override
    public void accept(final WeaponTypeMappingsBroadcastPayload payload) {
        Slashed.LOG.debug("Received weapon data mappings payload: {}", payload.mappings());
        final @Nullable ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            final RegistryAccess registries = level.registryAccess();
            final RegistryLookup<WeaponType> lookup = registries.lookupOrThrow(WeaponType.DYNAMIC_REGISTRY_KEY);
            WeaponTypeMappings.setMappings(payload.mappings(), lookup);
        }
    }
}
