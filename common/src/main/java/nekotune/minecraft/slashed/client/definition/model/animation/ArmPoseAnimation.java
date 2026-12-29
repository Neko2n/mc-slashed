package nekotune.minecraft.slashed.client.definition.model.animation;

import java.util.List;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.client.util.PoseUtils;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.HumanoidArm;

public record ArmPoseAnimation(List<PoseKeyframe> keyframes) {
    
    public static final Codec<ArmPoseAnimation> CODEC = RecordCodecBuilder.create(i -> i.group(
            ExtraCodecs.nonEmptyList(PoseKeyframe.CODEC.listOf()).fieldOf("keyframes")
                    .forGetter(ArmPoseAnimation::keyframes))
            .apply(i, ArmPoseAnimation::new));

    public void applyTransform(final PoseStack poseStack, final HumanoidArm arm,
            final float progress, final float partialTicks) {
        PoseKeyframe from = keyframes.getFirst(), to = from;
        for (final PoseKeyframe k : keyframes) {
            to = k;
            if (k.time() >= progress) break;
            from = k;
        }
        final float t = from == to ? 1f
                : to.easing().apply(PoseUtils.keyframe(progress, from.time(), to.time()));
        final boolean flipped = arm == HumanoidArm.LEFT;
        final Vector3f pos = new Vector3f(from.translation()).lerp(to.translation(), t).div(16f);
        poseStack.translate((flipped ? -1f : 1f) * pos.x, pos.y, pos.z);
        poseStack.mulPose(from.rotation(flipped).slerp(to.rotation(flipped), t));
    }
}