package dev.nekotune.critical_combat.common.server.network;

import dev.nekotune.critical_combat.common.core.extension.player.CCPlayer_;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand.SwingPayload;
import dev.nekotune.critical_combat.common.server.network.CCServerNetworkHandler.PayloadHandler;
import net.minecraft.server.level.ServerPlayer;

public final class SwingPayloadHandler implements PayloadHandler<SwingPayload> {

    @Override
    public void accept(final SwingPayload payload, final ServerPlayer sender) {
        final CCPlayer_ ccplayer = CCPlayer_.get(sender);
        final PlayerHand hand = payload.offhand()
                ? ccplayer.offhand
                : ccplayer.mainhand;
        hand.trySwing(payload.swingType());
    }
}
