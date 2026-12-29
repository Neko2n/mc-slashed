package nekotune.minecraft.slashed.client.network;

import java.util.function.Consumer;

import nekotune.minecraft.slashed.common.core.network.payload.CrackParticlesBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.HitFXBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.WeaponTypeMappingsBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.SwingBroadcastPayload;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class SlashedClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();

        network.handle$S2C(WeaponTypeMappingsBroadcastPayload.TYPE, new WeaponTypeMappingsBroadcastPayloadHandler());
        network.handle$S2C(SwingBroadcastPayload.TYPE, new SwingBroadcastPayloadHandler());
        network.handle$S2C(HitFXBroadcastPayload.TYPE, new HitFXBroadcastPayloadHandler());
        network.handle$S2C(CrackParticlesBroadcastPayload.TYPE, new CrackParticlesBroadcastPayloadHandler());
    }

    private SlashedClientNetworkHandler() {
    }

    @FunctionalInterface
    public static interface PayloadHandler<T extends CustomPacketPayload> extends Consumer<T> {

        public void accept(final T payload);
    }
}
