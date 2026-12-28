package nekotune.minecraft.slashed.common.server.network;

import nekotune.minecraft.slashed.common.core.network.payload.InterruptChargingPayload;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.server.network.SlashedServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class InterruptChargingPayloadHandler implements PayloadHandler<InterruptChargingPayload> {

    @Override
    public void accept(final InterruptChargingPayload payload, final ServerPlayer sender) {
        SlashedPlayer_.get(sender).attackCharge.interrupt();
    }
}
