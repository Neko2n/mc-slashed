package dev.nekotune.slashed.common.server.network;

import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand.SwingPayload;
import dev.nekotune.slashed.common.server.network.SlashedServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class SwingPayloadHandler implements PayloadHandler<SwingPayload> {

    @Override
    public void accept(final SwingPayload payload, final ServerPlayer sender) {
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(sender);
        final PlayerHand hand = payload.offhand()
                ? slashedPlayer.offhand
                : slashedPlayer.mainhand;
        hand.trySwing(payload.swingType());
    }
}
