package nekotune.minecraft.slashed.client.extension.model;

import java.util.Optional;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel;
import nekotune.minecraft.slashed.client.definition.WeaponTypeModelsReloadListener;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponPoseAnimations.ChargePoseAnimations;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponPoseAnimations.SwingPoseAnimations.SwingPoseAnimationSet;
import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.SwingPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.SwingPoseAnimation.RecoveryAnimationType;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.mixin.minecraft.client.ItemInHandRendererMixin;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Extends the functionality of the ItemInHandRenderer for
 * {@link Slashed}
 * 
 * @see ItemInHandRendererMixin
 */
@ParametersAreNonnullByDefault
public final class SlashedItemInHandRenderer_ {

    /**
     * Returns the extension associated with the given ItemInHandRenderer.
     * 
     * @param renderer The ItemInHandRenderer to get the extension for
     * @return SlashedItemInHandRenderer extension for the given renderer
     */
    @SuppressWarnings("unchecked")
    public static SlashedItemInHandRenderer_ get(final ItemInHandRenderer renderer) {
        return ((ClassExtensionMixin<SlashedItemInHandRenderer_>) renderer).slashed$getExtension();
    }

    private static final Matrix4f NO_TRANSFORM = new Matrix4f();

    public final ItemInHandRenderer itemInHandRenderer;
    public final Minecraft minecraft;
    public final EntityRenderDispatcher entityRenderDispatcher;
    public final ItemRenderer itemRenderer;

    private float weakBlockTicks = 0f;

    /**
     * @see ItemInHandRendererMixin#slashed$initItemInHandRendererExtension
     */
    public SlashedItemInHandRenderer_(final ItemInHandRenderer itemInHandRenderer,
            final Minecraft minecraft, final EntityRenderDispatcher entityRenderDispatcher,
            final ItemRenderer itemRenderer) {
        this.itemInHandRenderer = itemInHandRenderer;
        this.minecraft = minecraft;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.itemRenderer = itemRenderer;
    }

    /**
     * @see ItemInHandRendererMixin#slashed$hookRenderArmWithItem
     */
    public final void renderArmWithItem(
            final AbstractClientPlayer player,
            final float partialTicks,
            final float pitch,
            final InteractionHand hand,
            final ItemStack stack,
            final float equippedProgress,
            final PoseStack poseStack,
            final MultiBufferSource buffer,
            final int combinedLight,
            final CallbackInfo ci) {

        // Disable arm rendering when the arm is disabled
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        if (hand == InteractionHand.OFF_HAND && !slashedPlayer.isOffhandEnabled()) {
            ci.cancel();
            return;
        }

        if (player.isScoping() || player.isAutoSpinAttack())
            return;

        // Only apply the custom renderer to weapons
        final SlashedItem_ slashedItem = SlashedItem_.get(stack.getItem());
        final @Nullable WeaponType weapon = slashedItem.asWeapon();
        if (weapon == null)
            return;

        if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0
                && player.getUsedItemHand() == hand)
            return;

        final boolean isMainhand = hand == InteractionHand.MAIN_HAND;

        final HumanoidArm arm = isMainhand
                ? player.getMainArm()
                : player.getMainArm().getOpposite();
        final PlayerHand playerHand = isMainhand
                ? slashedPlayer.mainhand
                : slashedPlayer.offhand;

        poseStack.pushPose();
        poseStack.mulPose(this.getItemArmTransform(stack, arm));
        poseStack.mulPose(this.getItemArmEquipTransform(stack, arm, equippedProgress));

        Matrix4f swingTransform = new Matrix4f();
        Matrix4f chargeTransform = new Matrix4f();
        RecoveryAnimationType recoveryType = RecoveryAnimationType.RAISE;

        float attackRecovery = playerHand.getSwingRecovery(partialTicks);
        attackRecovery *= attackRecovery * attackRecovery;
        final float swingCharge = slashedPlayer.attackCharge.getSwingCharge(partialTicks);
        final float heavyCharge = slashedPlayer.attackCharge.getHeavyCharge(partialTicks);
        final @Nullable PlayerHand.Swing swing = playerHand.getLastSwing();
        if (swing != null && ItemStack.isSameItem(swing.itemInHand, stack)) {
            final @Nullable SwingPoseAnimation swingAnimationModel = this
                    .getItemArmSwingAnimationModel(stack, swing, partialTicks);
            if (swingAnimationModel != null) {
                final Optional<ArmPoseAnimation> swingAnimation = swingAnimationModel.lookup();
                if (swingAnimation.isPresent()) {
                    final float durationTicks = swingAnimationModel.lengthForSwing(swing)
                            * SharedConstants.TICKS_PER_SECOND;
                    final float t = swing.getAnimationProgress(partialTicks, durationTicks);
                    if (t < 1f) {
                        final PoseStack p = new PoseStack();
                        p.pushPose();
                        swingAnimation.get().applyTransform(p, arm, t, partialTicks);
                        swingTransform = p.last().pose();
                        recoveryType = swingAnimationModel.recoveryType();
                        attackRecovery = recoveryType != RecoveryAnimationType.NONE
                                ? Mth.map(t, 0f, 1f, 1f, attackRecovery)
                                : 1f;
                    }
                }
            }
        }
        if (hand == InteractionHand.MAIN_HAND && (swingCharge > 0f || heavyCharge > 0f)) {
            chargeTransform = getItemArmChargeTransform(stack, arm, swingCharge, heavyCharge, partialTicks);
        }

        attackRecovery = Mth.map(equippedProgress, 0f, 1f, attackRecovery, 1f);
        poseStack.mulPose(this.getItemArmRecoverTransform(stack, arm, attackRecovery, recoveryType));
        poseStack.mulPose(swingTransform);
        poseStack.mulPose(chargeTransform);

        final boolean isRightArm = arm == HumanoidArm.RIGHT;
        final ItemDisplayContext displayContext = isRightArm
                ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        this.itemInHandRenderer.renderItem(player, stack, displayContext, !isRightArm,
                poseStack, buffer, combinedLight);
        poseStack.popPose();
        ci.cancel(); // Override vanilla rendering
    }

    /**
     * @see ItemInHandRendererMixin#slashed$hookApplyUseAnimationTransform
     */
    public void applyUseAnimationTransform(final PoseStack poseStack,
            final ItemStack stack, final AbstractClientPlayer player,
            final HumanoidArm arm, final float partialTicks) {
        poseStack.mulPose(this.getItemArmUseTransform(stack, player, arm, partialTicks));
    }

    /** Derived from {@link ItemInHandRenderer#applyItemArmTransform} */
    private Matrix4f getItemArmTransform(final ItemStack stack, final HumanoidArm arm) {
        final Matrix4f transform = new Matrix4f();
        final int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        transform.translate((float) i * 0.56f, -0.52f, -0.72f);
        return transform;
    }

    /** Derived from {@link ItemInHandRenderer#applyItemArmTransform} */
    protected Matrix4f getItemArmEquipTransform(final ItemStack stack, final HumanoidArm arm,
            final float equippedProgress) {
        final Matrix4f transform = new Matrix4f();
        transform.translate(0f, equippedProgress * -0.6f, 0f);
        return transform;
    }

    /**
     * Returns the transform to apply to the player's arm based on their
     * current attack strength.
     * 
     * @param stack          The item being held in the given arm
     * @param arm            The arm being posed
     * @param attackStrength The player's current attack strength
     * @param recoveryType   The type of recovery animation to use
     * @return The transform to apply to the player's arm.
     */
    protected Matrix4f getItemArmRecoverTransform(final ItemStack stack,
            final HumanoidArm arm, final float attackStrength,
            final RecoveryAnimationType recoveryType) {
        return switch (recoveryType) {
            case NONE -> {
                final Matrix4f transform = new Matrix4f();
                transform.translate(0f, (1f - attackStrength) * 0.4f, 0f);
                yield transform;
            }
            case RAISE -> getItemArmEquipTransform(stack, arm, (1f - attackStrength));
            case LOWER -> {
                final Matrix4f transform = new Matrix4f();
                transform.translate(0f, (attackStrength - 1f) * 0.4f, 0f);
                yield transform;
            }
        };
    }

    /**
     * Returns the transform to apply to the player's arm for using the given item.
     * 
     * @param stack        The item being held in the given arm
     * @param player       The client player
     * @param arm          The arm being posed
     * @param partialTicks Partial ticks
     * @return The transform to apply to the player's arm.
     */
    protected Matrix4f getItemArmUseTransform(final ItemStack stack,
            final AbstractClientPlayer player, final HumanoidArm arm,
            final float partialTicks) {
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final float lf = arm == HumanoidArm.RIGHT ? 1f : -1f;
        final PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        final SlashedItem_ slashedItem = SlashedItem_.get(stack.getItem());
        if (slashedItem.canBlock()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(lf * 45f));
            poseStack.mulPose(Axis.XP.rotationDegrees(-90f));
        }
        if (player.isBlocking() && slashedPlayer.blockingState.isWeak()) {
            final float wobbleY = Mth.sin(this.weakBlockTicks * (float) Math.PI / 5f / 10f);
            final float wobbleZ = Mth.sin(this.weakBlockTicks * (float) Math.PI / 7f / 10f);
            poseStack.translate(0f, 0.005f * wobbleY, 0.01f * wobbleZ);
            poseStack.mulPose(Axis.XP.rotationDegrees(1f * wobbleZ));
            this.weakBlockTicks += partialTicks;
        } else {
            this.weakBlockTicks = 0f;
        }
        return poseStack.last().pose();
    }

    /**
     * Returns the animation to apply to the player's arm for swinging with the
     * given item.
     * 
     * @param stack        The item being held in the given arm
     * @param swing        The player's active swing
     * @param partialTicks Partial ticks
     * @return The animation for the player swinging that should play
     */
    protected @Nullable SwingPoseAnimation getItemArmSwingAnimationModel(final ItemStack stack,
            final PlayerHand.Swing swing, final float partialTicks) {
        final @Nullable WeaponType weapon = SlashedItem_.asWeapon(stack);
        if (weapon == null)
            return null;
        final @Nullable WeaponTypeModel model = WeaponTypeModelsReloadListener.get(weapon);
        if (model == null)
            return null;
        final SwingPoseAnimationSet animationModels = switch (swing.swingType) {
            case ATTACK -> model.animations().swing().attack();
            case DIG -> model.animations().swing().dig();
        };
        final @Nullable WeaponAttack heavyAttack = weapon.heavyAttack();
        final SwingPoseAnimation animationModel;
        if (heavyAttack != null && swing.attack == heavyAttack) {
            animationModel = animationModels.heavySwing();
        } else {
            animationModel = animationModels.swing();
        }
        return animationModel;
    }

    /**
     * Returns the transform to apply to the player's arm for charging with the
     * given item.
     * 
     * @param stack        The item being held in the given arm
     * @param arm          The arm being posed
     * @param swingCharge  The progress [0-1] of the player's charge to swing
     * @param heavyCharge  The progress [0-1] of the player's charge to heavy swing
     * @param partialTicks Partial ticks
     * @return The transform to apply to the player's arm.
     */
    protected Matrix4f getItemArmChargeTransform(final ItemStack stack, final HumanoidArm arm,
            final float swingCharge, final float heavyCharge, final float partialTicks) {
        final @Nullable WeaponType weapon = SlashedItem_.asWeapon(stack);
        if (weapon == null)
            return NO_TRANSFORM;
        final @Nullable WeaponTypeModel model = WeaponTypeModelsReloadListener.get(weapon);
        if (model == null)
            return NO_TRANSFORM;
        final ChargePoseAnimations animationModels = model.animations().charge();
        final PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        if (weapon.attack().charge() > 0f) {
            animationModels.swing().lookup().ifPresent(animation -> animation
                    .applyTransform(poseStack, arm, swingCharge, partialTicks));
            animationModels.heavy().lookup().ifPresent(animation -> animation
                    .applyTransform(poseStack, arm, heavyCharge, partialTicks));
        } else {
            animationModels.swing().lookup().ifPresent(animation -> animation
                    .applyTransform(poseStack, arm, heavyCharge, partialTicks));
            animationModels.heavy().lookup().ifPresent(animation -> animation
                    .applyTransform(poseStack, arm, heavyCharge, partialTicks));
        }
        return poseStack.last().pose();
    }
}
