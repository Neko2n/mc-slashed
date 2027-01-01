package nekotune.minecraft.slashed.client.definition.model.animation;

import java.util.Locale;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

/**
 * Represents an animation for an arm while swinging.
 * 
 * @param animation      The ID of the animation to play
 * @param lengthOverride The length of the animation, in seconds. If not
 *                       present, the animation's length scales to the length of
 *                       the swing.
 * @param showRecovery   Whether to show the standard attack recovery animation
 *                       on top of this swinging animation.
 */
public record SwingPoseAnimation(ResourceLocation animation, Optional<Float> lengthOverride,
        RecoveryAnimationType recoveryType) implements IArmPoseAnimationResource {

    public static final Codec<SwingPoseAnimation> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("animation").forGetter(SwingPoseAnimation::animation),
            Codec.FLOAT.optionalFieldOf("length_override").forGetter(SwingPoseAnimation::lengthOverride),
            RecoveryAnimationType.CODEC.optionalFieldOf("recovery_type", RecoveryAnimationType.RAISE)
                    .forGetter(SwingPoseAnimation::recoveryType))
            .apply(i, SwingPoseAnimation::new));

    /**
     * Gets the length of the animation for the given swing.
     * 
     * @param swing The swing this animation is representing
     * @return The length of the animation, in seconds
     */
    public float lengthForSwing(final PlayerHand.Swing swing) {
        return this.lengthOverride.orElse(swing.durationTicks / (float) SharedConstants.TICKS_PER_SECOND);
    }

    public static enum RecoveryAnimationType implements StringRepresentable {
        NONE,
        RAISE,
        LOWER;

        public static final Codec<RecoveryAnimationType> CODEC = StringRepresentable
                .fromEnum(RecoveryAnimationType::values);

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
