package nekotune.minecraft.slashed.client.network;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import nekotune.minecraft.slashed.common.core.network.payload.HitFXBroadcastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

public final class HitFXBroadcastPayloadHandler implements PayloadHandler<HitFXBroadcastPayload> {

    @Override
    public void accept(final HitFXBroadcastPayload payload) {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable ClientLevel level = minecraft.level;
        if (level != null) {
            final @Nullable Entity entity = level.getEntity(payload.hitEntityId());
            if (entity != null) {
                payload.hitEffect().play(minecraft.player, entity);
            }
        }
    }
}
