package nekotune.minecraft.slashed.client.logic;

import java.util.Objects;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class FieldOfViewModifierLogic {

    public static float get() {
        float modifier = 1f;
        final Minecraft mc = Minecraft.getInstance();
        final LocalPlayer player = Objects.requireNonNull(mc.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final @Nullable WeaponCapability heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());

        /**
         * Zoom in FOV while charging attacks.
         */
        if (slashedPlayer.attackCharge.isCharging()) {
            final float swingCharge = slashedPlayer.attackCharge.getSwingCharge(0f);
            final float specialCharge = slashedPlayer.attackCharge.getSpecialCharge(0f);
            final float modifierStrength = SlashedConfig.HEAVY_CHARGE_FOV_STRENGTH.get().floatValue();
            final float a = 1.8f;
            final float f2 = Math.max(0f, specialCharge * a - (a - 1f));
            float zoom = 1f;
            if (heldWeapon != null && heldWeapon.chargeRequirement() > 0f)
                zoom -= swingCharge * swingCharge * modifierStrength * 0.6f;
            zoom -= f2 * f2 * modifierStrength * 0.4f;
            final float fovEffectScale = mc.options.fovEffectScale().get().floatValue();
            modifier *= Mth.lerp(fovEffectScale, 1f, zoom);
        }

        return modifier;
    }

    private FieldOfViewModifierLogic() {
    }
}
