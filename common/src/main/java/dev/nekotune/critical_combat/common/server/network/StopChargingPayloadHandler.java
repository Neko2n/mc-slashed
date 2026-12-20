package dev.nekotune.critical_combat.common.server.network;

import dev.nekotune.critical_combat.common.core.extension.player.AttackChargeTracker.StopChargingPayload;
import dev.nekotune.critical_combat.common.core.extension.player.CCPlayer_;
import dev.nekotune.critical_combat.common.server.network.CCServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class StopChargingPayloadHandler implements PayloadHandler<StopChargingPayload> {

    @Override
    public void accept(final StopChargingPayload payload, final ServerPlayer sender) {
        CCPlayer_.get(sender).attackCharge.stop();
    }
}
