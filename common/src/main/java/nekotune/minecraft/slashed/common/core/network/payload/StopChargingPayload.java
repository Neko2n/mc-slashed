package nekotune.minecraft.slashed.common.core.network.payload;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.server.network.StopChargingPayloadHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * @see StopChargingPayloadHandler
 */
public record StopChargingPayload(boolean consume) implements CustomPacketPayload {

    public static final Type<StopChargingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "charge_stop"));

    public static final StreamCodec<ByteBuf, StopChargingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, StopChargingPayload::consume,
            StopChargingPayload::new);

    @Override
    public Type<StopChargingPayload> type() {
        return TYPE;
    }
}
