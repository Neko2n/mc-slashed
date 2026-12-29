package nekotune.minecraft.slashed.client.network;

import nekotune.minecraft.slashed.client.logic.effects.CrackParticlesLogic;
import nekotune.minecraft.slashed.client.network.SlashedClientNetworkHandler.PayloadHandler;
import nekotune.minecraft.slashed.common.core.network.payload.CrackParticlesBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.CrackParticlesBroadcastPayload.CrackParticlesForBlock;
import net.minecraft.client.Minecraft;

public final class CrackParticlesBroadcastPayloadHandler implements PayloadHandler<CrackParticlesBroadcastPayload> {

    @Override
    public void accept(final CrackParticlesBroadcastPayload payload) {
        if (Minecraft.getInstance().level == null)
            return;
        for (final CrackParticlesForBlock particles : payload.particles()) {
            for (int i = 0; i < particles.count(); i++)
                CrackParticlesLogic.addCrackParticles(particles.blockPos(), particles.blockFace());
        }
    }
}
