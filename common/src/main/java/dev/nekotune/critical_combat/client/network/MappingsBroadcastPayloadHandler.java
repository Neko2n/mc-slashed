package dev.nekotune.critical_combat.client.network;

import javax.annotation.Nullable;

import dev.nekotune.critical_combat.client.network.CCClientNetworkHandler.PayloadHandler;
import dev.nekotune.critical_combat.common.CriticalCombat;
import dev.nekotune.critical_combat.common.core.extension.CCItem_;
import dev.nekotune.critical_combat.common.core.extension.CCItem_.MappingsBroadcastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;

public final class MappingsBroadcastPayloadHandler implements PayloadHandler<MappingsBroadcastPayload> {

    @Override
    public void accept(final MappingsBroadcastPayload payload) {
        CriticalCombat.LOG.debug("Received WeaponCapability mappings payload: {}", payload.mappings());
        final @Nullable ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            final RegistryAccess registries = level.registryAccess();
            CCItem_.setMappings(payload.mappings(), registries);
        }
    }
}
