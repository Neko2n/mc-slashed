package nekotune.minecraft.slashed.mixin.minecraft.common;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * Modifies how mobs attack depending on the type of weapon they're holding.
 */
@Mixin(MeleeAttackGoal.class)
public abstract class MeleeAttackGoalMixin {

    private static final float LIGHT_WEAPON_COOLDOWN_DIVISOR = 1f;

    @Shadow
    @Final
    protected PathfinderMob mob;
    @Shadow
    private int ticksUntilNextAttack;

    /**
     * Make mobs attack twice as fast when they're using a LIGHT-type weapon.
     * 
     * @see MeleeAttackGoalMixin#slashed$fasterLightWeaponAttacks(CallbackInfoReturnable)
     */
    @Inject(method = "resetAttackCooldown", at = @At("TAIL"))
    private void slashed$fasterLightWeaponAttacks(final CallbackInfo ci) {
        final @Nullable WeaponCapability weapon = SlashedItem_.asWeapon(this.mob.getWeaponItem());
        if (weapon != null) {
            this.ticksUntilNextAttack /= attackIntervalDivisor(weapon);
        }
    }

    /**
     * Make mobs attack twice as fast when they're using a LIGHT-type weapon.
     * 
     * @see MeleeAttackGoalMixin#slashed$fasterLightWeaponAttacks(CallbackInfo)
     */
    @Inject(method = "getAttackInterval", at = @At("RETURN"), cancellable = true)
    private void slashed$fasterLightWeaponAttacks(final CallbackInfoReturnable<Integer> cir) {
        final @Nullable WeaponCapability weapon = SlashedItem_.asWeapon(this.mob.getWeaponItem());
        if (weapon != null) {
            cir.setReturnValue(Math.round(cir.getReturnValue() / attackIntervalDivisor(weapon)));
        }
    }

    private static float attackIntervalDivisor(final WeaponCapability weapon) {
        return (2f - weapon.cooldownRequirement()) * LIGHT_WEAPON_COOLDOWN_DIVISOR;
    }
}
