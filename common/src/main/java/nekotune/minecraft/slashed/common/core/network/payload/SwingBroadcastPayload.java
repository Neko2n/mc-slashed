package nekotune.minecraft.slashed.common.core.network.payload;

import nekotune.minecraft.slashed.client.network.SwingBroadcastPayloadHandler;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand.Swing;
import nekotune.minecraft.slashed.common.core.network.SlashedStreamCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;

/**
 * @see SwingBroadcastPayloadHandler
 */
public record SwingBroadcastPayload(
        int entityId,
        InteractionHand hand,
        Swing.Type swingType) implements CustomPacketPayload {

    public static final Type<SwingBroadcastPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "swing_broadcast"));

    public static final StreamCodec<ByteBuf, SwingBroadcastPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SwingBroadcastPayload::entityId,
            SlashedStreamCodecs.INTERACTION_HAND, SwingBroadcastPayload::hand,
            Swing.Type.STREAM_CODEC, SwingBroadcastPayload::swingType,
            SwingBroadcastPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
