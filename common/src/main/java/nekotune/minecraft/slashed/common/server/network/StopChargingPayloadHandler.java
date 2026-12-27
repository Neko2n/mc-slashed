package nekotune.minecraft.slashed.common.server.network;

import nekotune.minecraft.slashed.common.core.network.payload.StopChargingPayload;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.server.network.SlashedServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class StopChargingPayloadHandler implements PayloadHandler<StopChargingPayload> {

    @Override
    public void accept(final StopChargingPayload payload, final ServerPlayer sender) {
        SlashedPlayer_.get(sender).attackCharge.stop(payload.consume());
    }
}
