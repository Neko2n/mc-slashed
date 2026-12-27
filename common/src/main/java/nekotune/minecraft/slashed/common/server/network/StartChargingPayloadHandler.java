package nekotune.minecraft.slashed.common.server.network;

import nekotune.minecraft.slashed.common.core.network.payload.StartChargingPayload;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.server.network.SlashedServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class StartChargingPayloadHandler implements PayloadHandler<StartChargingPayload> {

    @Override
    public void accept(final StartChargingPayload payload, final ServerPlayer sender) {
        SlashedPlayer_.get(sender).attackCharge.start();
    }
}
