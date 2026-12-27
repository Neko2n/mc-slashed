package dev.nekotune.slashed.client.logic;

import javax.annotation.Nullable;

import dev.nekotune.slashed.common.core.content.registry.SlashedSoundEvents;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Updates the charged attack charging sounds
 */
public final class ChargeAttackSoundsLogic {

    private static boolean chargeSoundPlayed = false;
    private static boolean overchargeSoundPlayed = false;

    public static void run() {
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = minecraft.player;
        if (player == null)
            return;
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        if (!slashedPlayer.attackCharge.isCharging()) {
            ChargeAttackSoundsLogic.chargeSoundPlayed = false;
            ChargeAttackSoundsLogic.overchargeSoundPlayed = false;
            return;
        }
        final @Nullable WeaponCapability heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
        if (!ChargeAttackSoundsLogic.chargeSoundPlayed
                && heldWeapon != null
                && heldWeapon.chargeRequirement() > 0f
                && slashedPlayer.attackCharge.shouldSwing()) {
            player.playSound(SlashedSoundEvents.HEAVY_CHARGE_SWING.get(), 1f, 1f);
            ChargeAttackSoundsLogic.chargeSoundPlayed = true;
        }
        if (!ChargeAttackSoundsLogic.overchargeSoundPlayed
                // TODO config toggle for special attacks
                && slashedPlayer.attackCharge.shouldSpecialAttack()) {
            player.playSound(SlashedSoundEvents.HEAVY_CHARGE_CRIT.get(), 1f, 1f);
            ChargeAttackSoundsLogic.overchargeSoundPlayed = true;
        }
    }

    private ChargeAttackSoundsLogic() {
    }
}
