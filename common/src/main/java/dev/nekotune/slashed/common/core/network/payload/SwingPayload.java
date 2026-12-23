package dev.nekotune.slashed.common.core.network.payload;

import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand.Swing;
import dev.nekotune.slashed.common.core.network.SlashedStreamCodecs;
import dev.nekotune.slashed.common.server.network.SwingPayloadHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;

/**
 * @see SwingPayloadHandler
 */
public record SwingPayload(
        InteractionHand hand,
        Swing.Type swingType) implements CustomPacketPayload {

    public static final Type<SwingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "swing"));

    public static final StreamCodec<ByteBuf, SwingPayload> STREAM_CODEC = StreamCodec.composite(
            SlashedStreamCodecs.INTERACTION_HAND, SwingPayload::hand,
            Swing.Type.STREAM_CODEC, SwingPayload::swingType,
            SwingPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
