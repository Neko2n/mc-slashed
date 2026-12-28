package nekotune.minecraft.slashed.client.logic.player;

import java.util.Objects;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;

public final class ClientChargeAttackLogic {

    public static void accept(final boolean isHeld, final CallbackInfo swing,
            final Runnable attack) {
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = Objects.requireNonNull(minecraft.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final boolean isCharging = slashedPlayer.attackCharge.isCharging();
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
        final boolean holdingChargeReqWeapon = heldWeapon != null
                && heldWeapon.chargeRequirement() > 0f;
        if (!slashedPlayer.attackCharge.canCharge()) {
            if (isCharging)
                slashedPlayer.attackCharge.interrupt();
            if (holdingChargeReqWeapon)
                swing.cancel();
            return;
        }
        if (isHeld) {
            final @Nullable HitResult lookingAt = minecraft.hitResult;

            // Prioritize mining when possible
            if (lookingAt == null
                    || lookingAt.getType() != HitResult.Type.BLOCK
                    || holdingChargeReqWeapon
                    || slashedPlayer.attackCharge.shouldHeavyAttack()) {
                if (!isCharging)
                    slashedPlayer.attackCharge.start();

                // Disable mining while charging up a heavy attack
                swing.cancel();
            }
        } else if (isCharging) {
            final boolean shouldAttack = slashedPlayer.attackCharge.shouldSwing();
            if (shouldAttack) {
                attack.run();
            } else {
                slashedPlayer.attackCharge.interrupt();
                if (holdingChargeReqWeapon)
                    swing.cancel();
            }
        }
    }

    private ClientChargeAttackLogic() {
    }
}
