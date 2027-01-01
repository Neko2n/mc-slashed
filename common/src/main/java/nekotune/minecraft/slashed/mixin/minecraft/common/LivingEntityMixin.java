package nekotune.minecraft.slashed.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import nekotune.minecraft.slashed.common.core.extension.SlashedLivingEntity_;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

@Mixin(value = LivingEntity.class)
public abstract class LivingEntityMixin implements ClassExtensionMixin<SlashedLivingEntity_> {

    @Shadow
    protected abstract void hurtCurrentlyUsedShield(final float damage);

    @Unique
    private final SlashedLivingEntity_ slashed$livingEntityExtension = new SlashedLivingEntity_(
            (LivingEntity) (Object) this);

    @Override
    public SlashedLivingEntity_ slashed$getExtension() {
        return this.slashed$livingEntityExtension;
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

    @ModifyExpressionValue(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDamageSourceBlocked(Lnet/minecraft/world/damagesource/DamageSource;)Z"))
    private boolean slashed$hookTryGuard(final boolean blocked,
            final DamageSource source, final float amount) {
        if (!blocked)
            return false;
        return this.slashed$livingEntityExtension
                .tryGuard(source, amount, this::hurtCurrentlyUsedShield);
    }

    @WrapOperation(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private void slashed$wrapHurtKnockback(final LivingEntity self, final double strength,
            final double x, final double z, final Operation<Void> original,
            final DamageSource source, final float amount) {
        this.slashed$livingEntityExtension.hurtKnockback(source, strength, x, z,
                () -> original.call(self, strength, x, z));
    }
}
