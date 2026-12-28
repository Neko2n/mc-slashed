package nekotune.minecraft.slashed.client.logic;

import nekotune.minecraft.slashed.common.SlashedConfig;

public final class SlashedClientTickLogic {

    public static void run() {
        if (SlashedConfig.ATTACK_CHARGE_SOUNDS.get()) {
            ChargeAttackSoundsLogic.run();
        }
    }

    private SlashedClientTickLogic() {
    }
}
