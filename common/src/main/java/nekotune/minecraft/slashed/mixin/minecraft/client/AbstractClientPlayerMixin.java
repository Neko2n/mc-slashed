package nekotune.minecraft.slashed.mixin.minecraft.client;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

@Mixin(value = AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {

    /**
     * Zoom in FOV while charging a heavy attack.
     */
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void slashed$zoomWhileChargingAttack(final CallbackInfoReturnable<Float> cir) {
        final AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        if (!slashedPlayer.attackCharge.isCharging())
            return;
        final float swingCharge = slashedPlayer.attackCharge.getSwingCharge(0f);
        final float specialCharge = slashedPlayer.attackCharge.getSpecialCharge(0f);
        final float modifierStrength = SlashedConfig.HEAVY_CHARGE_FOV_STRENGTH.get().floatValue();
        final @Nullable WeaponCapability heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
        float zoom = 1f;
        if (heldWeapon != null && heldWeapon.chargeRequirement() > 0f)
            zoom -= swingCharge * swingCharge * modifierStrength * 0.6f;
        zoom -= specialCharge * specialCharge * modifierStrength * 0.4f;
        final float fovEffectScale = Minecraft.getInstance().options.fovEffectScale().get().floatValue();
        cir.setReturnValue(cir.getReturnValue() * Mth.lerp(fovEffectScale, 1f, zoom));
    }
}