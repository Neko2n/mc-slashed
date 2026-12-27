package nekotune.minecraft.slashed.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.common.core.extension.SlashedLivingEntity_;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Mixin(value = LivingEntity.class)
public abstract class LivingEntityMixin implements ClassExtensionMixin<SlashedLivingEntity_> {

    @Unique
    private final SlashedLivingEntity_ slashed$livingEntityExtension = new SlashedLivingEntity_(
            (LivingEntity) (Object) this);

    @Override
    public SlashedLivingEntity_ slashed$getExtension() {
        return this.slashed$livingEntityExtension;
    }

    // @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    // private void slashed$hookTick(final CallbackInfo ci) {
    //     this.slashed$livingEntityExtension.tick(ci);
    // }

    @Inject(method = "getKnockback", at = @At("RETURN"), cancellable = true)
    private void slashed$hookGetKnockback(final Entity attacker, final DamageSource damageSource,
            final CallbackInfoReturnable<Float> cir) {
        this.slashed$livingEntityExtension.getKnockback(attacker, damageSource, cir);
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float slashed$modifyHurtAmount(final float amount, final DamageSource source) {
        return this.slashed$livingEntityExtension.modifyHurtAmount(amount, source);
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void slashed$hookHurt(final DamageSource source, final float amount,
            final CallbackInfoReturnable<Boolean> cir) {
        this.slashed$livingEntityExtension.hurt(source, amount, cir);
    }

    @Inject(method = "handleEntityEvent", at = @At("HEAD"), cancellable = true)
    private void slashed$hookHandleEntityEvent(final byte id, final CallbackInfo ci) {
        this.slashed$livingEntityExtension.handleEntityEvent(id, ci);
    }

    @ModifyConstant(method = "getCurrentSwingDuration", constant = @Constant(intValue = 6))
    private int slashed$hookGetCurrentSwingDuration(final int original) {
        return this.slashed$livingEntityExtension.getCurrentSwingDuration(original);
    }

    @ModifyConstant(method = "isBlocking", constant = @Constant(intValue = 5))
    private int slashed$modifyBlockingDelay(final int original) {
        return this.slashed$livingEntityExtension.modifyBlockingDelay(original);
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V", shift = At.Shift.AFTER))
    private void slashed$hookBlockedDamage(final DamageSource source, final float amount,
            final CallbackInfoReturnable<Boolean> cir) {
        this.slashed$livingEntityExtension.blockedDamage(source, amount);
    }

    // @Inject(method = "startUsingItem", at = @At(value = "HEAD"), cancellable = true)
    // private void slashed$hookStartUsingItem(final InteractionHand hand,
    //         final CallbackInfo ci) {
    //     this.slashed$livingEntityExtension.startUsingItem(hand, ci);
    // }
}
