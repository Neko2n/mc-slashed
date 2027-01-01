package nekotune.minecraft.slashed.client.network;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.extension.debug.AttackHitboxDebugRenderer;
import nekotune.minecraft.slashed.client.extension.debug.SlashedDebugRenderer_;
import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.definition.AttackHitbox;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.network.payload.SwingBroadcastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class SwingBroadcastPayloadHandler implements PayloadHandler<SwingBroadcastPayload> {

    private static final int DEBUG_HITBOX_HIT_COLOR = 0xAAFF0000;
    private static final int DEBUG_HITBOX_MISS_COLOR = 0xAAFFFF00;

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
                final @Nullable PlayerHand.Swing swing = hand.trySwing(payload.swingType());
                if (swing != null) {
                    this.handleSuccessfulSwing(swing);
                }
            }
        }
    }

    private void handleSuccessfulSwing(final PlayerHand.Swing swing) {
        final Minecraft minecraft = Minecraft.getInstance();

        // Render debug overlay for hitboxes
        final @Nullable WeaponAttack attack = swing.attack;
        if (attack != null) {
            final @Nullable AttackHitbox hitbox = attack.hitbox();
            if (hitbox != null) {
                // TODO config setting for the length that hitbox debugs should linger
                final AttackHitboxDebugRenderer hitboxDebugRenderer = SlashedDebugRenderer_.get(minecraft.debugRenderer).attackHitboxRenderer;
                hitboxDebugRenderer.add(hitbox, swing.hand.slashedPlayer.player,
                        DEBUG_HITBOX_HIT_COLOR, DEBUG_HITBOX_MISS_COLOR, 100L);
            }
        }
    }
}
