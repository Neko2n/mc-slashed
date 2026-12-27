package nekotune.minecraft.slashed.common.server.network;

import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.network.payload.SwingPayload;
import nekotune.minecraft.slashed.common.server.network.SlashedServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class SwingPayloadHandler implements PayloadHandler<SwingPayload> {

    @Override
    public void accept(final SwingPayload payload, final ServerPlayer sender) {
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(sender);
        final PlayerHand hand = switch(payload.hand()) {
            case MAIN_HAND -> slashedPlayer.mainhand;
            case OFF_HAND -> slashedPlayer.offhand;
        };
        hand.trySwing(payload.swingType());
    }
}
