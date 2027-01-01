package nekotune.minecraft.slashed.client.definition.model.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.sounds.SoundEvent;

public record SoundEffect(SoundEvent sound, float volume, float pitch) {
    
    public static final Codec<SoundEffect> CODEC = RecordCodecBuilder.create(i -> i.group(
        SoundEvent.DIRECT_CODEC.fieldOf("sound")
                .forGetter(SoundEffect::sound),
        Codec.FLOAT.optionalFieldOf("volume", 1f)
                .forGetter(SoundEffect::volume),
        Codec.FLOAT.optionalFieldOf("pitch", 1f)
                .forGetter(SoundEffect::pitch)
    ).apply(i, SoundEffect::new));
}
