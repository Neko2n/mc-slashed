package dev.nekotune.slashed.client.sounds;

import dev.nekotune.slashed.common.core.content.registry.SlashedSoundEvents;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.player.LocalPlayer;

public final class HeavyAttackChargeSounds {
    
    private static boolean chargeSoundPlayed = false;
    private static boolean overchargeSoundPlayed = false;

    /**
     * Updates the heavy attack charging sounds
     */
    public static void tick(final LocalPlayer player) {
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        if (!slashedPlayer.attackCharge.isCharging()) {
            HeavyAttackChargeSounds.chargeSoundPlayed = false;
            HeavyAttackChargeSounds.overchargeSoundPlayed = false;
            return;
        }
        if (!HeavyAttackChargeSounds.chargeSoundPlayed
                && slashedPlayer.attackCharge.shouldSwing()) {
            player.playSound(SlashedSoundEvents.HEAVY_CHARGE_SWING.get(), 1f, 1f);
            HeavyAttackChargeSounds.chargeSoundPlayed = true;
        }
        if (!HeavyAttackChargeSounds.overchargeSoundPlayed
                && slashedPlayer.attackCharge.shouldCrit()) {
            player.playSound(SlashedSoundEvents.HEAVY_CHARGE_CRIT.get(), 1f, 1f);
            HeavyAttackChargeSounds.overchargeSoundPlayed = true;
        }
    }

    private HeavyAttackChargeSounds() {
    }
}
