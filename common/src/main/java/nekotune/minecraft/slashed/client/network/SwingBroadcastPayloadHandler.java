package nekotune.minecraft.slashed.client.network;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.network.payload.SwingBroadcastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class SwingBroadcastPayloadHandler implements PayloadHandler<SwingBroadcastPayload> {

    @Override
    public void accept(final SwingBroadcastPayload payload) {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable ClientLevel level = minecraft.level;
        if (level != null) {
            final @Nullable Entity entity = level.getEntity(payload.entityId());
            if (entity != null
                    && entity instanceof final Player player
                    && !player.isLocalPlayer()) {
                final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
                final PlayerHand hand = switch (payload.hand()) {
                    case MAIN_HAND -> slashedPlayer.mainhand;
                    case OFF_HAND -> slashedPlayer.offhand;
                };
                hand.trySwing(payload.swingType());
            }
        }
    }
}
