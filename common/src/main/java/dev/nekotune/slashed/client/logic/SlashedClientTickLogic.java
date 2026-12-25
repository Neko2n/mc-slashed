package dev.nekotune.slashed.client.logic;

import dev.nekotune.slashed.common.SlashedConfig;

public final class SlashedClientTickLogic {

    public static void run() {
        if (SlashedConfig.HEAVY_CHARGE_SOUNDS.get()) {
            ChargeAttackSoundsLogic.run();
        }
    }

    private SlashedClientTickLogic() {
    }
}
