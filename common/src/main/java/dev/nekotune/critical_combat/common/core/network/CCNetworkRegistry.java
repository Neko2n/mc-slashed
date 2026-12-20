package dev.nekotune.critical_combat.common.core.network;

import dev.nekotune.critical_combat.common.core.definition.HitEffect.HitFXBroadcastPayload;
import dev.nekotune.critical_combat.common.core.extension.CCItem_.MappingsBroadcastPayload;
import dev.nekotune.critical_combat.common.core.extension.player.AttackChargeTracker.StartChargingPayload;
import dev.nekotune.critical_combat.common.core.extension.player.AttackChargeTracker.StopChargingPayload;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand.SwingBroadcastPayload;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand.SwingPayload;
import dev.nekotune.platform.Platform;
import dev.nekotune.platform.PlatformNetwork;

public final class CCNetworkRegistry {

    public static void registerPayloads() {
        final PlatformNetwork network = Platform.get().network();

        // Client-to-server routes
        network.register$C2S(SwingPayload.TYPE, SwingPayload.STREAM_CODEC);
        network.register$C2S(StartChargingPayload.TYPE, StartChargingPayload.STREAM_CODEC);
        network.register$C2S(StopChargingPayload.TYPE, StopChargingPayload.STREAM_CODEC);

        // Server-to-client routes
        network.register$S2C(MappingsBroadcastPayload.TYPE, MappingsBroadcastPayload.STREAM_CODEC);
        network.register$S2C(SwingBroadcastPayload.TYPE, SwingBroadcastPayload.STREAM_CODEC);
        network.register$S2C(HitFXBroadcastPayload.TYPE, HitFXBroadcastPayload.STREAM_CODEC);
    }

    private CCNetworkRegistry() {
    }
}
