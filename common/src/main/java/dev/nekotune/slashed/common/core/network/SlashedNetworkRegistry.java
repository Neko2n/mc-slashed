package dev.nekotune.slashed.common.core.network;

import dev.nekotune.slashed.common.core.definition.HitEffect.HitFXBroadcastPayload;
import dev.nekotune.slashed.common.core.extension.SlashedItem_.MappingsBroadcastPayload;
import dev.nekotune.slashed.common.core.extension.player.AttackChargeTracker.StartChargingPayload;
import dev.nekotune.slashed.common.core.extension.player.AttackChargeTracker.StopChargingPayload;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand.SwingBroadcastPayload;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand.SwingPayload;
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
