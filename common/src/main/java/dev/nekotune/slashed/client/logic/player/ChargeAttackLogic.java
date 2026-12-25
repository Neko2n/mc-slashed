package dev.nekotune.slashed.client.logic.player;

import java.util.Objects;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class ChargeAttackLogic {

    public static void apply(final boolean isHeld, final CallbackInfo swing,
            final Runnable attack) {
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = Objects.requireNonNull(minecraft.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final boolean isCharging = slashedPlayer.attackCharge.isCharging();
        if (!slashedPlayer.attackCharge.canCharge()) {
            if (isCharging)
                slashedPlayer.attackCharge.stop(false);
            return;
        }
        if (isHeld) {
            if (!isCharging && slashedPlayer.mainhand.isSwingRecovered())
                slashedPlayer.attackCharge.start();
            swing.cancel(); // Disable mining while charging up a heavy attack
        } else if (isCharging) {
            final boolean consume = slashedPlayer.attackCharge.shouldSwing();
            if (consume) {
                attack.run();
            }
            slashedPlayer.attackCharge.stop(consume);
        }
    }

    private ChargeAttackLogic() {
    }
}
