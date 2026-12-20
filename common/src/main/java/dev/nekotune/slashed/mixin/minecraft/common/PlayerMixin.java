package dev.nekotune.slashed.mixin.minecraft.common;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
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

import dev.nekotune.slashed.mixin.ClassExtensionMixin;
import dev.nekotune.slashed.common.SlashedConfig;
import dev.nekotune.slashed.common.core.content.AttackType;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_.SynchedData;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(value = Player.class)
public abstract class PlayerMixin implements ClassExtensionMixin<SlashedPlayer_> {

    @Unique
    private static final SynchedData slashed$synchedData = new SynchedData(
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN));

    @Unique
    private final SlashedPlayer_ slashed$playerExtension = new SlashedPlayer_((Player) (Object) this,
            slashed$synchedData);

    @Override
    public SlashedPlayer_ slashed$getExtension() {
        return this.slashed$playerExtension;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void slashed$hookDefineSynchedData(final SynchedEntityData.Builder builder, final CallbackInfo ci) {
        SlashedPlayer_.defineSynchedData(builder, slashed$synchedData);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void slashed$hookTick(final CallbackInfo ci) {
        this.slashed$playerExtension.tick(ci);
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    public void slashed$hookAttack(final Entity target, final CallbackInfo ci) {
        this.slashed$playerExtension.attack(target, ci);
    }

    @Inject(method = "hurt", at = @At("RETURN"), cancellable = true)
    private void slashed$hookHurt(final DamageSource source, final float amount,
            final CallbackInfoReturnable<Boolean> cir) {
        this.slashed$playerExtension.hurt(source, amount, cir);
    }

    @Inject(method = "getWeaponItem", at = @At("HEAD"), cancellable = true)
    private void slashed$overrideWeaponItem(final CallbackInfoReturnable<ItemStack> cir) {
        final PlayerHand attackingHand = this.slashed$playerExtension.attackingHand();
        if (attackingHand != null)
            cir.setReturnValue(attackingHand.getItemInHand());
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double slashed$useHandAttributes(final Player player,
            final Holder<Attribute> attribute, final Operation<Double> original) {
        final @Nullable PlayerHand hand = this.slashed$playerExtension.attackingHand();
        return hand != null
                ? hand.getAttributeValue(attribute)
                : original.call(player, attribute);
    }

    @Inject(method = "getCurrentItemAttackStrengthDelay", at = @At("HEAD"), cancellable = true)
    public void slashed$removeAttackCDForLightWeapons(final CallbackInfoReturnable<Float> cir) {
        final Player player = (Player) (Object) this;
        if (player.isHolding(stack -> SlashedItem_.get(stack.getItem()).isAttackType(AttackType.SPAM))) {
            cir.setReturnValue(Float.MIN_NORMAL);
        }
    }

    @ModifyVariable(method = "attack", ordinal = 2, at = @At(value = "STORE", ordinal = 0))
    private boolean slashed$changeCritCriteria(final boolean defaultCriteria, final Entity target) {
        final Player player = (Player) (Object) this;
        final SlashedItem_ slashedItem = SlashedItem_.get(player.getWeaponItem().getItem());
        final @Nullable WeaponCapability heldWeapon = slashedItem.asWeapon();
        if (heldWeapon == null)
            return false; // Non-weapons can no longer crit
        return heldWeapon.attackType().shouldCrit(player, target);
    }

    @ModifyConstant(method = "disableShield", constant = @Constant(intValue = 100))
    private int slashed$changeShieldDisableCooldown(final int original) {
        return Mth.ceil(SlashedConfig.BLOCK_COOLDOWN_BROKEN.get() * SharedConstants.TICKS_PER_SECOND);
    }

    @Inject(method = "hurtCurrentlyUsedShield", at = @At(value = "HEAD"), cancellable = true)
    private void slashed$hookHurtCurrentlyUsedShield(final float damageAmount,
            final CallbackInfo ci) {
        this.slashed$playerExtension.hurtCurrentlyUsedShield(damageAmount, ci);
    }

    @Inject(method = "getItemBySlot", at = @At("HEAD"), cancellable = true)
    private void slashed$hookGetItemBySlot(final EquipmentSlot slot,
            final CallbackInfoReturnable<ItemStack> cir) {
        this.slashed$playerExtension.getItemBySlot(slot, cir);
    }

    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttackStrengthScale(F)F"))
    private float slashed$overrideAttackStrength(final float original) {
        return this.slashed$playerExtension.attackCharge.canCharge()
                ? 1f
                : this.slashed$playerExtension.attackingHand() != null
                        ? this.slashed$playerExtension.attackStrength()
                        : original;
    }

    @Inject(method = "attack", at = @At("RETURN"))
    private void slashed$endAttack(final Entity target,
            final CallbackInfo ci) {
        this.slashed$playerExtension.endAttack();
    }
}
