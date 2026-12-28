package nekotune.minecraft.slashed.mixin.minecraft.client;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.player.LocalPlayer;

@Mixin(value = LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Shadow
    protected int sprintTriggerTime;

    /**
     * Slow the player down while charging a heavy attack.
     */
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(ZF)V", shift = At.Shift.AFTER))
    private void slashed$slowWhileChargingAttack(final CallbackInfo ci) {
        final LocalPlayer player = (LocalPlayer) (Object) this;
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        if (slashedPlayer.attackCharge.isCharging() && !player.isPassenger()) {
            final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
            final float speed = heldWeapon != null
                    ? heldWeapon.chargeSlowdown()
                    : WeaponType.DEFAULT_CHARGE_SLOWDOWN;
            player.input.leftImpulse *= speed;
            player.input.forwardImpulse *= speed;
            if (!SlashedConfig.CAN_SPRINT_DURING_CHARGE.get()) {
                this.sprintTriggerTime = 0;
            }
        }
    }
}