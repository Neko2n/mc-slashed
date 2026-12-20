package dev.nekotune.critical_combat.client.network;

import javax.annotation.Nullable;

import dev.nekotune.critical_combat.client.network.CCClientNetworkHandler.PayloadHandler;
import dev.nekotune.critical_combat.common.core.extension.player.CCPlayer_;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand;
import dev.nekotune.critical_combat.common.core.extension.player.PlayerHand.SwingBroadcastPayload;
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
                final CCPlayer_ ccplayer = CCPlayer_.get(player);
                final PlayerHand hand = payload.offhand()
                        ? ccplayer.offhand
                        : ccplayer.mainhand;
                hand.trySwing(payload.swingType());
            }
        }
    }
}
