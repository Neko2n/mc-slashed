package dev.nekotune.slashed.client.logic;

import dev.nekotune.slashed.common.core.content.registry.SlashedSoundEvents;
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
        if (!ChargeAttackSoundsLogic.chargeSoundPlayed
                && slashedPlayer.attackCharge.shouldSwing()) {
            player.playSound(SlashedSoundEvents.HEAVY_CHARGE_SWING.get(), 1f, 1f);
            ChargeAttackSoundsLogic.chargeSoundPlayed = true;
        }
        if (!ChargeAttackSoundsLogic.overchargeSoundPlayed
                && slashedPlayer.attackCharge.shouldCrit()) {
            player.playSound(SlashedSoundEvents.HEAVY_CHARGE_CRIT.get(), 1f, 1f);
            ChargeAttackSoundsLogic.overchargeSoundPlayed = true;
        }
    }

    private ChargeAttackSoundsLogic() {
    }
}
