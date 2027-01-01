package nekotune.minecraft.slashed.client.definition.model.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.core.definition.particle.SwingParticleType;

public record SwingEffect(SwingParticleType particle, SoundEffect sound) {
    
    public static final Codec<SwingEffect> CODEC = RecordCodecBuilder.create(i -> i.group(
        SwingParticleType.DIRECT_CODEC.fieldOf("particle")
                .forGetter(SwingEffect::particle),
        SoundEffect.CODEC.fieldOf("sound")
                .forGetter(SwingEffect::sound)
    ).apply(i, SwingEffect::new));
}
