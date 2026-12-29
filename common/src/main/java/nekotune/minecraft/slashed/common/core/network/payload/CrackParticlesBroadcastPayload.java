package nekotune.minecraft.slashed.common.core.network.payload;

import java.util.HashSet;
import java.util.Set;

import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CrackParticlesBroadcastPayload(Set<CrackParticlesForBlock> particles) implements CustomPacketPayload {

    public static final Type<CrackParticlesBroadcastPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "crack_particles_broadcast"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrackParticlesBroadcastPayload> STREAM_CODEC = StreamCodec
            .composite(
                    ByteBufCodecs.collection(HashSet::new, CrackParticlesForBlock.STREAM_CODEC),
                    CrackParticlesBroadcastPayload::particles,
                    CrackParticlesBroadcastPayload::new);

    @Override
    public Type<CrackParticlesBroadcastPayload> type() {
        return TYPE;
    }

    public static record CrackParticlesForBlock(int count, BlockPos blockPos,
            Direction blockFace) {

        public static final StreamCodec<RegistryFriendlyByteBuf, CrackParticlesForBlock> STREAM_CODEC = StreamCodec
                .composite(
                        ByteBufCodecs.VAR_INT, CrackParticlesForBlock::count,
                        BlockPos.STREAM_CODEC, CrackParticlesForBlock::blockPos,
                        Direction.STREAM_CODEC, CrackParticlesForBlock::blockFace,
                        CrackParticlesForBlock::new);
    }
}
