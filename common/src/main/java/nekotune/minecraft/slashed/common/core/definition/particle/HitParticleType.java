package nekotune.minecraft.slashed.common.core.definition.particle;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedRegistries;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class HitParticleType extends ParticleType<HitParticleType.HitParticleOptions> {

    public static final Codec<HitParticleType> DIRECT_CODEC = SlashedRegistries.HIT_PARTICLE_TYPES.registry.byNameCodec();

    public static final StreamCodec<RegistryFriendlyByteBuf, HitParticleType> STREAM_CODEC = ByteBufCodecs
            .registry(SlashedRegistries.HIT_PARTICLE_TYPES.key);

    public HitParticleType() {
        super(false);
    }

    @Override
    public MapCodec<HitParticleOptions> codec() {
        return HitParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, HitParticleOptions> streamCodec() {
        return HitParticleOptions.STREAM_CODEC;
    }

    @ParametersAreNonnullByDefault
    public record HitParticleOptions(HitParticleType type, boolean placeholder) implements ParticleOptions {

        public static final MapCodec<HitParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            HitParticleType.DIRECT_CODEC.fieldOf("type")
                    .forGetter(HitParticleOptions::type),
            Codec.BOOL.fieldOf("placeholder")
                    .forGetter(HitParticleOptions::placeholder)
        ).apply(instance, HitParticleOptions::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, HitParticleOptions> STREAM_CODEC = new StreamCodec<>() {

            @Override
            public HitParticleOptions decode(final RegistryFriendlyByteBuf buffer) {
                return new HitParticleOptions(
                        HitParticleType.STREAM_CODEC.decode(buffer),
                        ByteBufCodecs.BOOL.decode(buffer));
            }

            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final HitParticleOptions options) {
                HitParticleType.STREAM_CODEC.encode(buffer, options.type());
                ByteBufCodecs.BOOL.encode(buffer, options.placeholder());
            }
        };

        @Override
        public HitParticleType getType() {
            return this.type;
        }
    }
}
