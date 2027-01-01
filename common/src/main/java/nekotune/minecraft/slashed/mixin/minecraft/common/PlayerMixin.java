package nekotune.minecraft.slashed.mixin.minecraft.common;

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
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.SlashedLivingEntity_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_.SynchedData;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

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

    @WrapMethod(method = "attack")
    private void slashed$wrapAttack(final Entity target, final Operation<Void> operation) {
        this.slashed$playerExtension.attack$WRAP(target, t -> operation.call(t));
    }

    @Inject(method = "attack", at = @At("TAIL"))
    public void slashed$hookSuccessfulAttack(final Entity target, final CallbackInfo ci) {
        this.slashed$playerExtension.attack$TAIL(target);
    }

    @Inject(method = "hurt", at = @At("RETURN"), cancellable = true)
    private void slashed$hookHurt(final DamageSource source, final float amount,
            final CallbackInfoReturnable<Boolean> cir) {
        this.slashed$playerExtension.hurt(source, amount, cir);
    }

    @Inject(method = "getWeaponItem", at = @At("HEAD"), cancellable = true)
    private void slashed$overrideWeaponItem(final CallbackInfoReturnable<ItemStack> cir) {
        final @Nullable PlayerHand.Swing activeAttack = this.slashed$playerExtension.getActiveAttackSwing();
        if (activeAttack != null)
            cir.setReturnValue(activeAttack.itemInHand);
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double slashed$useHandAttributes(final Player player,
            final Holder<Attribute> attribute, final Operation<Double> original) {
        final @Nullable PlayerHand.Swing activeAttack = this.slashed$playerExtension.getActiveAttackSwing();
        if (activeAttack != null)
            return activeAttack.hand.getAttributeValueAsMainhand(attribute);
        return original.call(player, attribute);
    }

    @Inject(method = "getCurrentItemAttackStrengthDelay", at = @At("RETURN"), cancellable = true)
    public void slashed$removeAttackCDForLightWeapons(final CallbackInfoReturnable<Float> cir) {
        final Player player = (Player) (Object) this;
        final float original = cir.getReturnValue();
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getWeaponItem());
        if (heldWeapon != null) {
            cir.setReturnValue(Math.max(Float.MIN_NORMAL, original * heldWeapon.swingCooldown()));
        }
    }

    @ModifyVariable(method = "attack", ordinal = 2, at = @At(value = "STORE", ordinal = 0))
    private boolean slashed$changeCritCriteria(final boolean defaultCriteria, final Entity target) {
        final Player player = (Player) (Object) this;
        final @Nullable PlayerHand.Swing activeAttack = this.slashed$playerExtension.getActiveAttackSwing();
        final PlayerHand actingHand = activeAttack != null
                ? activeAttack.hand
                : this.slashed$playerExtension.mainhand;
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(actingHand.getItemInHand());
        if (heldWeapon == null)
            return SlashedConfig.ONLY_WEAPONS_CRIT.get() ? false : defaultCriteria;
        return heldWeapon.critCondition().shouldCrit(player, target, actingHand);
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

    @Inject(method = "getAttackStrengthScale", at = @At("HEAD"), cancellable = true)
    private void slashed$overrideAttackStrengthScale(final float adjustTicks,
            final CallbackInfoReturnable<Float> cir) {
        final @Nullable PlayerHand.Swing activeAttack = this.slashed$playerExtension.getActiveAttackSwing();
        if (activeAttack != null) {
            cir.setReturnValue(activeAttack.strength);
        }
    }

    /**
     * @see SlashedLivingEntity_#shouldDisableGuardItem
     */
    @ModifyExpressionValue(method = "blockUsingShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canDisableShield()Z"))
    private boolean slashed$ignoreVanillaShieldDisable(final boolean original) {
        return false;
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private void slashed$wrapAttackKnockback(final LivingEntity target, final double strength,
            final double x, final double z, final Operation<Void> original) {
        final @Nullable PlayerHand.Swing swing = this.slashed$playerExtension.getActiveAttackSwing();
        if (swing != null) {
            final @Nullable WeaponAttack attack = swing.attack;
            if (attack != null) {
                final Vec3 forward = new Vec3(-x, 0D, -z).normalize();
                final Vec3 scale = attack.knockback().scale(strength);
                SlashedLivingEntity_.get(target).applyKnockback(forward, scale);
                return;
            }
        }
        original.call(target, strength, x, z);
    }
}
