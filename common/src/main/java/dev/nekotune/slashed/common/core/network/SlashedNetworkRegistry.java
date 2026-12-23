package dev.nekotune.slashed.common.core.network;

import dev.nekotune.slashed.common.core.network.payload.HitFXBroadcastPayload;
import dev.nekotune.slashed.common.core.network.payload.MappingsBroadcastPayload;
import dev.nekotune.slashed.common.core.network.payload.StartChargingPayload;
import dev.nekotune.slashed.common.core.network.payload.StopChargingPayload;
import dev.nekotune.slashed.common.core.network.payload.SwingBroadcastPayload;
import dev.nekotune.slashed.common.core.network.payload.SwingPayload;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;

public final class SlashedNetworkRegistry {

    public static void registerPayloads() {
        final IPlatformNetwork network = Platform.get().network();

        // Client-to-server routes
        network.register$C2S(SwingPayload.TYPE, SwingPayload.STREAM_CODEC);
        network.register$C2S(StartChargingPayload.TYPE, StartChargingPayload.STREAM_CODEC);
        network.register$C2S(StopChargingPayload.TYPE, StopChargingPayload.STREAM_CODEC);

        // Server-to-client routes
        network.register$S2C(MappingsBroadcastPayload.TYPE, MappingsBroadcastPayload.STREAM_CODEC);
        network.register$S2C(SwingBroadcastPayload.TYPE, SwingBroadcastPayload.STREAM_CODEC);
        network.register$S2C(HitFXBroadcastPayload.TYPE, HitFXBroadcastPayload.STREAM_CODEC);
    }

    private SlashedNetworkRegistry() {
    }
}
