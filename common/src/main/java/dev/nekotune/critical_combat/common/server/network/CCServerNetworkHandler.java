package dev.nekotune.critical_combat.common.server.network;

import java.util.WeakHashMap;
import java.util.function.BiConsumer;

import dev.nekotune.critical_combat.common.core.extension.player.AttackChargeTracker.StartChargingPayload;
import dev.nekotune.critical_combat.common.core.extension.player.AttackChargeTracker.StopChargingPayload;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand.SwingPayload;
import dev.nekotune.platform.Platform;
import dev.nekotune.platform.PlatformNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class CCServerNetworkHandler {

    public static void registerPayloadHandlers() {
        final PlatformNetwork network = Platform.get().network();

        network.handle$C2S(SwingPayload.TYPE, new SwingPayloadHandler());
        network.handle$C2S(StartChargingPayload.TYPE, new StartChargingPayloadHandler());
        network.handle$C2S(StopChargingPayload.TYPE, new StopChargingPayloadHandler());
    }

    private CCServerNetworkHandler() {
    }

    public static final class RateLimiter {

        private final WeakHashMap<ServerPlayer, Integer> lastCallTicks = new WeakHashMap<>();
        private final int maxRateTicks;

        public RateLimiter(final int maxRateTicks) {
            this.maxRateTicks = maxRateTicks;
        }

        public boolean pcall(final ServerPlayer liable, final Runnable runnable) {
            final int lastCallTick = lastCallTicks.getOrDefault(liable, 0);
            final int now = liable.server.getTickCount();
            if (now - lastCallTick < this.maxRateTicks)
                return false;
            lastCallTicks.put(liable, now);
            runnable.run();
            return true;
        }
    }

    @FunctionalInterface
    public static interface PayloadHandler<T extends CustomPacketPayload> extends BiConsumer<T, ServerPlayer> {

        public void accept(final T payload, final ServerPlayer sender);
    }
}
