package nekotune.minecraft.slashed.common.core.network.payload;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.server.network.InterruptChargingPayloadHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * @see InterruptChargingPayloadHandler
 */
public record InterruptChargingPayload() implements CustomPacketPayload {

    private static final InterruptChargingPayload INSTANCE = new InterruptChargingPayload();
    public static final Type<InterruptChargingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "charge_interrupt"));
    public static final StreamCodec<ByteBuf, InterruptChargingPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<InterruptChargingPayload> type() {
        return TYPE;
    }
}
