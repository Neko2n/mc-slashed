package dev.nekotune.slashed.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.slashed.common.SlashedConfig;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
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
        final float attackCharge = slashedPlayer.attackCharge.get(0f);
        if (!slashedPlayer.attackCharge.isCharging())
            return;
        final float charge = Math.min(attackCharge, 1f);
        final float overflow = Math.max(1f, attackCharge) - 1f;
        final float modifierStrength = SlashedConfig.HEAVY_CHARGE_FOV_STRENGTH.get().floatValue();
        float zoom = 1f;
        zoom -= charge * charge * modifierStrength * 0.75f;
        zoom -= overflow * overflow * modifierStrength * 0.25f; 
        final float fovEffectScale = Minecraft.getInstance().options.fovEffectScale().get().floatValue();
        cir.setReturnValue(cir.getReturnValue() * Mth.lerp(fovEffectScale, 1f, zoom));
    }
}