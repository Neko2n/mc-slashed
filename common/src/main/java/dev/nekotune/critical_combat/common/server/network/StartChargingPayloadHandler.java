package dev.nekotune.critical_combat.common.server.network;

import dev.nekotune.critical_combat.common.core.extension.player.AttackChargeTracker.StartChargingPayload;
import dev.nekotune.critical_combat.common.core.extension.player.CCPlayer_;
import dev.nekotune.critical_combat.common.server.network.CCServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class StartChargingPayloadHandler implements PayloadHandler<StartChargingPayload> {

    @Override
    public void accept(final StartChargingPayload payload, final ServerPlayer sender) {
        CCPlayer_.get(sender).attackCharge.start();
    }
}
