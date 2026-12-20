package dev.nekotune.slashed.client.network;

import java.util.function.Consumer;

import dev.nekotune.slashed.common.core.definition.HitEffect.HitFXBroadcastPayload;
import dev.nekotune.slashed.common.core.extension.SlashedItem_.MappingsBroadcastPayload;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand.SwingBroadcastPayload;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class SlashedClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();

        network.handle$S2C(MappingsBroadcastPayload.TYPE, new MappingsBroadcastPayloadHandler());
        network.handle$S2C(SwingBroadcastPayload.TYPE, new SwingBroadcastPayloadHandler());
        network.handle$S2C(HitFXBroadcastPayload.TYPE, new HitFXBroadcastPayloadHandler());
    }

    private SlashedClientNetworkHandler() {
    }

    @FunctionalInterface
    public static interface PayloadHandler<T extends CustomPacketPayload> extends Consumer<T> {

        public void accept(final T payload);
    }
}
