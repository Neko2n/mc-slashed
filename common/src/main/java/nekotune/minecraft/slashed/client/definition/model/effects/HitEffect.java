package nekotune.minecraft.slashed.client.definition.model.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.core.definition.particle.HitParticleType;

public record HitEffect(HitParticleType particle, SoundEffect sound) {
    
    public static final Codec<HitEffect> CODEC = RecordCodecBuilder.create(i -> i.group(
        HitParticleType.DIRECT_CODEC.fieldOf("particle")
                .forGetter(HitEffect::particle),
        SoundEffect.CODEC.fieldOf("sound")
                .forGetter(HitEffect::sound)
    ).apply(i, HitEffect::new));
}
