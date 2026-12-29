package nekotune.minecraft.slashed.common.core.network.payload;

import nekotune.minecraft.slashed.client.network.HitFXBroadcastPayloadHandler;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.effect.HitEffect;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * @see HitFXBroadcastPayloadHandler
 */
public record HitFXBroadcastPayload(int hitEntityId, HitEffect hitEffect)
        implements CustomPacketPayload {
    public static final Type<HitFXBroadcastPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "hit_fx_broadcast"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HitFXBroadcastPayload> STREAM_CODEC = StreamCodec
            .composite(
                    ByteBufCodecs.VAR_INT, HitFXBroadcastPayload::hitEntityId,
                    HitEffect.STREAM_CODEC, HitFXBroadcastPayload::hitEffect,
                    HitFXBroadcastPayload::new);

    @Override
    public Type<HitFXBroadcastPayload> type() {
        return TYPE;
    }
}
