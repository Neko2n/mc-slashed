package nekotune.minecraft.slashed.client.bridge;

import nekotune.minecraft.slashed.client.logic.effects.CrackParticlesLogic;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;

public final class ClientBridgeHandlers {

    public static void subscribeAll() {

        ClientBridges.ADD_CRACK_PARTICLES.subscribe(particles -> {
            for (int i = 0; i < particles.amount(); i++)
                CrackParticlesLogic.addCrackParticles(particles.blockPos(), particles.blockFace());
        });
    }

    private ClientBridgeHandlers() {
    }
}
