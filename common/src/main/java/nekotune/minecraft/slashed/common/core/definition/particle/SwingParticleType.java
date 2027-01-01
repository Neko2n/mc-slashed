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
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class SwingParticleType extends ParticleType<SwingParticleType.SwingParticleOptions> {

    public static final Codec<SwingParticleType> DIRECT_CODEC = SlashedRegistries.SWING_PARTICLE_TYPES.registry.byNameCodec();

    public static final StreamCodec<RegistryFriendlyByteBuf, SwingParticleType> STREAM_CODEC = ByteBufCodecs
            .registry(SlashedRegistries.SWING_PARTICLE_TYPES.key);

    private final SwingParticleType.OptionsFactory optionsFactory;

    public SwingParticleType(final SwingParticleType.OptionsFactory optionsFactory) {
        super(false);
        this.optionsFactory = optionsFactory;
    }

    @Override
    public MapCodec<SwingParticleOptions> codec() {
        return SwingParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, SwingParticleOptions> streamCodec() {
        return SwingParticleOptions.STREAM_CODEC;
    }

    @ParametersAreNonnullByDefault
    public record SwingParticleOptions(SwingParticleType type,
            int followEntityId, boolean flipped, float yaw, float pitch, float roll,
            float scale, Vec3 offset)
            implements ParticleOptions {

        public static final int NO_ENTITY = -1;

        public static final MapCodec<SwingParticleOptions> CODEC = RecordCodecBuilder
                .mapCodec(instance -> instance.group(
                        SwingParticleType.DIRECT_CODEC.fieldOf("type")
                                .forGetter(SwingParticleOptions::type),
                        Codec.INT.optionalFieldOf("followEntityId", NO_ENTITY)
                                .forGetter(SwingParticleOptions::followEntityId),
                        Codec.BOOL.fieldOf("flipped").forGetter(SwingParticleOptions::flipped),
                        Codec.FLOAT.fieldOf("yaw").forGetter(SwingParticleOptions::yaw),
                        Codec.FLOAT.fieldOf("pitch").forGetter(SwingParticleOptions::pitch),
                        Codec.FLOAT.fieldOf("roll").forGetter(SwingParticleOptions::roll),
                        Codec.FLOAT.fieldOf("scale").forGetter(SwingParticleOptions::scale),
                        Vec3.CODEC.optionalFieldOf("offset", Vec3.ZERO).forGetter(SwingParticleOptions::offset))
                        .apply(instance, SwingParticleOptions::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, SwingParticleOptions> STREAM_CODEC = new StreamCodec<>() {

            @Override
            public SwingParticleOptions decode(final RegistryFriendlyByteBuf buffer) {
                return new SwingParticleOptions(SwingParticleType.STREAM_CODEC.decode(buffer),
                        ByteBufCodecs.VAR_INT.decode(buffer),
                        ByteBufCodecs.BOOL.decode(buffer),
                        ByteBufCodecs.FLOAT.decode(buffer),
                        ByteBufCodecs.FLOAT.decode(buffer),
                        ByteBufCodecs.FLOAT.decode(buffer),
                        ByteBufCodecs.FLOAT.decode(buffer),
                        new Vec3(ByteBufCodecs.VECTOR3F.decode(buffer)));
            }

            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final SwingParticleOptions options) {
                SwingParticleType.STREAM_CODEC.encode(buffer, options.type());
                ByteBufCodecs.VAR_INT.encode(buffer, options.followEntityId());
                ByteBufCodecs.BOOL.encode(buffer, options.flipped());
                ByteBufCodecs.FLOAT.encode(buffer, options.yaw());
                ByteBufCodecs.FLOAT.encode(buffer, options.pitch());
                ByteBufCodecs.FLOAT.encode(buffer, options.roll());
                ByteBufCodecs.FLOAT.encode(buffer, options.scale());
                ByteBufCodecs.VECTOR3F.encode(buffer, options.offset().toVector3f());
            }
        };

        @Override
        public SwingParticleType getType() {
            return this.type;
        }
    }

    @FunctionalInterface
    public static interface OptionsFactory {
    
        public SwingParticleOptions apply(final SwingParticleOptions original, final RandomSource random);
    }
}
