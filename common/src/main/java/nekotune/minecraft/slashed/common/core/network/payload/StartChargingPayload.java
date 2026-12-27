package nekotune.minecraft.slashed.common.core.network.payload;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.server.network.StartChargingPayloadHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * @see StartChargingPayloadHandler
 */
public record StartChargingPayload() implements CustomPacketPayload {
    private static final StartChargingPayload INSTANCE = new StartChargingPayload();
    public static final Type<StartChargingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "charge_start"));
    public static final StreamCodec<ByteBuf, StartChargingPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<StartChargingPayload> type() {
        return TYPE;
    }
}
