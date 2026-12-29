package nekotune.minecraft.slashed.client.content.model.animations;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import nekotune.minecraft.slashed.client.content.model.animations.FirstPersonChargePoses;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.util.Ease;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.ItemLike;

public class FirstPersonChargePoses {
    
    /**
     * Returns the charge animation associated with the given item.
     * 
     * @param item The item to look up the charge animation for
     * @return ChargeAnimation, or null if no charge animation is associated with the
     *         given item
     */
    public static @Nullable FirstPersonChargePose get(final ItemLike item) {
        final SlashedItem_ slashedItem = SlashedItem_.get(item);
        final @Nullable WeaponType heldWeapon = slashedItem.asWeapon();
        if (heldWeapon != null && heldWeapon.chargeRequirement() > 0f) {
            return switch (heldWeapon.pose()) {
                case THRUST -> FirstPersonChargePoses.THRUST;
                default -> FirstPersonChargePoses.BASIC;
            };
        }
        return null;
    }

    public static final FirstPersonChargePose BASIC = (final PoseStack poseStack, final HumanoidArm arm,
            final float swingCharge, final float heavyCharge, final float partialTicks) -> {
        poseStack.translate(0f, swingCharge * swingCharge * 0.1f, swingCharge * swingCharge * 0.1f);
        poseStack.translate(0f, heavyCharge * heavyCharge * 0.05f, heavyCharge * heavyCharge * 0.05f);
        poseStack.mulPose(Axis.XP.rotationDegrees(swingCharge * swingCharge * 5f));
        poseStack.mulPose(Axis.XP.rotationDegrees(heavyCharge * heavyCharge * 2f));
    };

    public static final FirstPersonChargePose THRUST = (final PoseStack poseStack, final HumanoidArm arm,
            final float swingCharge, final float heavyCharge, final float partialTicks) -> {
        final float f = arm == HumanoidArm.RIGHT ? 1f : -1f;
        final float windup = (float) Ease.inOutSine(swingCharge);
        poseStack.translate(windup * 0.1f * f, windup * -0.075f, windup * 0.25f);
        poseStack.translate(0f, swingCharge * swingCharge * 0.2f, swingCharge * swingCharge * 0.1f);
        poseStack.translate(0f, heavyCharge * heavyCharge * 0.05f, heavyCharge * heavyCharge * 0.05f);
        poseStack.mulPose(Axis.XP.rotationDegrees(windup * -70f));
        poseStack.mulPose(Axis.XP.rotationDegrees(swingCharge * swingCharge * 5f));
        poseStack.mulPose(Axis.XP.rotationDegrees(heavyCharge * heavyCharge * 2f));
    };

    @FunctionalInterface
    public static interface FirstPersonChargePose {
        public void applyTransform(final PoseStack poseStack, final HumanoidArm arm,
                final float swingCharge, final float heavyCharge, final float partialTicks);
    }
}
