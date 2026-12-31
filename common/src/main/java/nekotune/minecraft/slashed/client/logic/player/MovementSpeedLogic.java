package nekotune.minecraft.slashed.client.logic.player;

import java.util.Objects;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.mixin.minecraft.client.LocalPlayerMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * @see LocalPlayerMixin#slashed$runMovementLogic
 */
public final class MovementSpeedLogic {

    public static void run() {
        float forwardImpulse = 1f;
        float leftImpulse = 1f;

        final Minecraft mc = Minecraft.getInstance();
        final LocalPlayer player = Objects.requireNonNull(mc.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);

        // Charge slowdown
        if (slashedPlayer.attackCharge.isCharging() && !player.isPassenger()) {
            final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
            final float swingCharge = slashedPlayer.attackCharge.getSwingCharge(0f);
            final float heavyCharge = slashedPlayer.attackCharge.getHeavyCharge(0f);
            final float alpha;
            final float modifier;
            if (heldWeapon != null) {
                alpha = heldWeapon.attack().charge() > 0f
                        ? (swingCharge * swingCharge + heavyCharge * heavyCharge) / 2f
                        : heavyCharge * heavyCharge;
                modifier = heldWeapon.moveSpeedModifiers().charge();
            } else {
                alpha = 0f;
                modifier = WeaponType.MoveSpeedModifiers.NONE.charge();
            }
            final float mapped = Mth.map(alpha, 0f, 1f, 1f, modifier);
            forwardImpulse *= mapped;
            leftImpulse *= mapped;
        }

        // Block slowdown
        final @Nullable ItemStack blockingItem = slashedPlayer.blockingState.getBlockingItem();
        if (blockingItem != null) {
            final @Nullable WeaponType blockingWeapon = SlashedItem_.asWeapon(blockingItem);
            if (blockingWeapon != null) {
                final float modifier = blockingWeapon.moveSpeedModifiers().block();
                forwardImpulse *= modifier;
                leftImpulse *= modifier;
            }
        }

        // Swing slowdown (attack, heavy attack, dig)
        for (final PlayerHand hand : slashedPlayer.hands()) {
            final @Nullable PlayerHand.Swing activeSwing = hand.getActiveSwing();
            if (activeSwing == null)
                continue;
            final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(hand.getItemInHand());
            if (heldWeapon == null)
                continue;
            final @Nullable WeaponAttack heavyAttack = heldWeapon.heavyAttack();
            final boolean isHeavySwing = heavyAttack != null
                    && activeSwing.attack == heavyAttack;
            final float modifier = switch (activeSwing.swingType) {
                case ATTACK -> isHeavySwing
                        ? heldWeapon.moveSpeedModifiers().heavyAttack()
                        : heldWeapon.moveSpeedModifiers().attack();
                case DIG -> heldWeapon.moveSpeedModifiers().dig();
            };
            final float swingProgress = activeSwing.getProgress(0f);
            final float mapped = Mth.map(Mth.sqrt(swingProgress), 0f, 1f, modifier, 1f);
            forwardImpulse *= mapped;
            leftImpulse *= Math.pow(mapped, 0.5f);
        }

        player.input.forwardImpulse *= forwardImpulse;
        player.input.leftImpulse *= leftImpulse;
    }

    private MovementSpeedLogic() {
    }
}
