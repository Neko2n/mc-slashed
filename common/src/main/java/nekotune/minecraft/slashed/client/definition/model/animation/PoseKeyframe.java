package nekotune.minecraft.slashed.client.definition.model.animation;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;

/**
 * Represents a keyframe in a pose animation.
 * 
 * @param time        When this keyframe is reached, in the range of [0, 1]
 * @param translation Translation in 1/16ths of a block
 * @param rotation    XYZ euler rotation in degrees
 * @param easing      How this keyframe should be lerped with the previous
 *                    keyframe
 */
public record PoseKeyframe(float time, Easing easing,
        Vector3f translation, Vector3f rotation) {

    public static final Codec<PoseKeyframe> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("time").forGetter(PoseKeyframe::time),
            Easing.CODEC.fieldOf("easing").forGetter(PoseKeyframe::easing),
            ExtraCodecs.VECTOR3F.fieldOf("translation").forGetter(PoseKeyframe::translation),
            ExtraCodecs.VECTOR3F.fieldOf("rotation").forGetter(PoseKeyframe::rotation))
            .apply(i, PoseKeyframe::new));

    /**
     * Gets the rotation of the pose.
     * 
     * @param flipped Whether the rotation should be flipped
     * @return Rotation of the pose as a quaternion, in radians
     */
    public final Quaternionf rotation(final boolean flipped) {
        final float f = flipped ? -1f : 1f;
        return new Quaternionf().rotationXYZ(
                Mth.DEG_TO_RAD * this.rotation.x(),
                Mth.DEG_TO_RAD * f * this.rotation.y(),
                Mth.DEG_TO_RAD * f * this.rotation.z());
    }
}
