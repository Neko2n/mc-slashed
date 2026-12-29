package nekotune.minecraft.slashed.common.core.network;

import nekotune.minecraft.slashed.common.core.network.payload.CrackParticlesBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.HitFXBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.WeaponTypeMappingsBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.StartChargingPayload;
import nekotune.minecraft.slashed.common.core.network.payload.InterruptChargingPayload;
import nekotune.minecraft.slashed.common.core.network.payload.SwingBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.SwingPayload;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformNetwork;

public final class SlashedNetworkRegistry {

    public static void registerPayloads() {
        final IPlatformNetwork network = Platform.get().network();

        // Client-to-server routes
        network.register$C2S(SwingPayload.TYPE, SwingPayload.STREAM_CODEC);
        network.register$C2S(StartChargingPayload.TYPE, StartChargingPayload.STREAM_CODEC);
        network.register$C2S(InterruptChargingPayload.TYPE, InterruptChargingPayload.STREAM_CODEC);

        // Server-to-client routes
        network.register$S2C(WeaponTypeMappingsBroadcastPayload.TYPE, WeaponTypeMappingsBroadcastPayload.STREAM_CODEC);
        network.register$S2C(SwingBroadcastPayload.TYPE, SwingBroadcastPayload.STREAM_CODEC);
        network.register$S2C(HitFXBroadcastPayload.TYPE, HitFXBroadcastPayload.STREAM_CODEC);
        network.register$S2C(CrackParticlesBroadcastPayload.TYPE, CrackParticlesBroadcastPayload.STREAM_CODEC);
    }

    private SlashedNetworkRegistry() {
    }
}
