package nekotune.minecraft.slashed.client.definition.model.animation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

/**
 * Represents an animation for an arm while charging up a swing.
 * 
 * @param animation      The ID of the animation to play
 */
public record ChargePoseAnimation(ResourceLocation animation)
        implements IArmPoseAnimationResource {

    public static final Codec<ChargePoseAnimation> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("animation").forGetter(ChargePoseAnimation::animation))
            .apply(i, ChargePoseAnimation::new));
}
