package dev.nekotune.critical_combat.client.network;

import java.util.function.Consumer;

import dev.nekotune.critical_combat.common.core.definition.HitEffect.HitFXBroadcastPayload;
import dev.nekotune.critical_combat.common.core.extension.CCItem_.MappingsBroadcastPayload;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand.SwingBroadcastPayload;
import dev.nekotune.platform.Platform;
import dev.nekotune.platform.PlatformNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class CCClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final PlatformNetwork network = Platform.get().network();

        network.handle$S2C(MappingsBroadcastPayload.TYPE, new MappingsBroadcastPayloadHandler());
        network.handle$S2C(SwingBroadcastPayload.TYPE, new SwingBroadcastPayloadHandler());
        network.handle$S2C(HitFXBroadcastPayload.TYPE, new HitFXBroadcastPayloadHandler());
    }

    private CCClientNetworkHandler() {
    }

    @FunctionalInterface
    public static interface PayloadHandler<T extends CustomPacketPayload> extends Consumer<T> {

        public void accept(final T payload);
    }
}
