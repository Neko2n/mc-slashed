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

    public static void accept(final boolean isHeld, final CallbackInfo continueAttack,
            final StartAttackFunction startAttack, final StartAttackFunction startChargedAttack) {
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = Objects.requireNonNull(minecraft.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final boolean isCharging = slashedPlayer.attackCharge.isCharging();
        final float heavyCharge = slashedPlayer.attackCharge.getHeavyCharge(0f);
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
        final boolean holdingChargeReqWeapon = heldWeapon != null
                && heldWeapon.attack().charge() > 0f;
        if (!slashedPlayer.attackCharge.canCharge()) {
            if (isCharging)
                slashedPlayer.attackCharge.interrupt();
            if (holdingChargeReqWeapon)
                continueAttack.cancel();
            return;
        }
        if (isHeld) {
            final @Nullable HitResult attackTarget = ClientAttackTargetLogic.get();

            // Prioritize mining when possible
            if (attackTarget == null
                    || attackTarget.getType() != HitResult.Type.BLOCK
                    || holdingChargeReqWeapon
                    || heavyCharge >= 0.6f
                    || slashedPlayer.attackCharge.shouldHeavyAttack()) {
                if (!isCharging)
                    slashedPlayer.attackCharge.start();

                // Disable mining while charging up a heavy attack
                continueAttack.cancel();
            }
        } else if (isCharging) {
            final boolean attacked;
            if (slashedPlayer.attackCharge.shouldHeavyAttack()
                    || (slashedPlayer.attackCharge.shouldSwing()
                            && holdingChargeReqWeapon)) {
                attacked = startChargedAttack.tryRun();
            } else if (heavyCharge >= 0.6f) {
                attacked = startAttack.tryRun();
            } else {
                attacked = false;
                if (holdingChargeReqWeapon)
                    continueAttack.cancel();
            }
            if (!attacked)
                slashedPlayer.attackCharge.interrupt();
        }
    }

    private ClientChargeAttackLogic() {
    }

    @FunctionalInterface
    public static interface StartAttackFunction {
    
        public boolean tryRun();
    }
}
