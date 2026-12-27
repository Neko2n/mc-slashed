package nekotune.minecraft.slashed.client.logic;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.common.core.content.registry.SlashedSoundEvents;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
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
