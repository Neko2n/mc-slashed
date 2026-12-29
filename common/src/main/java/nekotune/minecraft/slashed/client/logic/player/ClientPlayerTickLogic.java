package nekotune.minecraft.slashed.client.logic.player;

import nekotune.minecraft.slashed.client.logic.effects.ChargeAttackSoundsLogic;
import nekotune.minecraft.slashed.common.SlashedConfig;

public final class ClientPlayerTickLogic {

    public static void run() {
        if (SlashedConfig.ATTACK_CHARGE_SOUNDS.get()) {
            ChargeAttackSoundsLogic.run();
        }
    }

    private ClientPlayerTickLogic() {
    }
}
