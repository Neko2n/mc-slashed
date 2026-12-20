package dev.nekotune.slashed.common.server.network;

import dev.nekotune.slashed.common.core.extension.player.AttackChargeTracker.StartChargingPayload;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import dev.nekotune.slashed.common.server.network.SlashedServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class StartChargingPayloadHandler implements PayloadHandler<StartChargingPayload> {

    @Override
    public void accept(final StartChargingPayload payload, final ServerPlayer sender) {
        SlashedPlayer_.get(sender).attackCharge.start();
    }
}
