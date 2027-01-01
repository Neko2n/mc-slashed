package nekotune.minecraft.slashed.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import nekotune.minecraft.slashed.client.extension.model.SlashedItemInHandRenderer_;
import nekotune.minecraft.slashed.common.core.extension.SlashedItemStack_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

@Mixin(value = ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin implements ClassExtensionMixin<SlashedItemInHandRenderer_> {

    @Unique
    private SlashedItemInHandRenderer_ slashed$itemInHandRendererExtension;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Override
    public SlashedItemInHandRenderer_ slashed$getExtension() {
        return this.slashed$itemInHandRendererExtension;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void slashed$initItemInHandRendererExtension(final Minecraft minecraft,
            final EntityRenderDispatcher entityRenderDispatcher, final ItemRenderer itemRenderer,
            final CallbackInfo ci) {
        final ItemInHandRenderer itemInHandRenderer = (ItemInHandRenderer) (Object) this;
        this.slashed$itemInHandRendererExtension = new SlashedItemInHandRenderer_(
                itemInHandRenderer, minecraft, entityRenderDispatcher, itemRenderer);
    }

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void slashed$hookRenderArmWithItem(
            final AbstractClientPlayer player,
            final float partialTicks,
            final float pitch,
            final InteractionHand hand,
            final float swingProgress,
            final ItemStack stack,
            final float equippedProgress,
            final PoseStack poseStack,
            final MultiBufferSource buffer,
            final int combinedLight,
            final CallbackInfo ci) {
        this.slashed$itemInHandRendererExtension
                .renderArmWithItem(player, partialTicks, pitch, hand, stack,
                        equippedProgress, poseStack, buffer, combinedLight, ci);
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", shift = At.Shift.AFTER), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/UseAnim;"), to = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isAutoSpinAttack()Z")), require = 1)
    private void slashed$hookApplyUseAnimationTransform(
            final AbstractClientPlayer player,
            final float partialTicks,
            final float pitch,
            final InteractionHand hand,
            final float swingProgress,
            final ItemStack stack,
            final float equippedProgress,
            final PoseStack poseStack,
            final MultiBufferSource buffer,
            final int combinedLight,
            final CallbackInfo ci) {
        final HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm()
                : player.getMainArm().getOpposite();
        this.slashed$itemInHandRendererExtension
                .applyUseAnimationTransform(poseStack, stack, player, arm, partialTicks);
    }

    /**
     * Only play the equip animation when you're actually equipping the item.
     */
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"))
    private float slashed$onlyAnimateOnEquip(final float original) {
        final LocalPlayer localPlayer = this.minecraft.player;
        if (localPlayer != null) {
            final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(localPlayer);
            return slashedPlayer.mainhand.getEquipProgress(1f);
        }
        return original;
    }

    /**
     * Only play the equip animation when you're actually equipping the item.
     */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean slashed$ignoreDurabilityOnEquip(final ItemStack rendered, final ItemStack held,
            final Operation<Boolean> original) {
        return original.call(rendered, held)
                || SlashedItemStack_.sameItemIgnoreDurability(rendered, held);
    }
}
