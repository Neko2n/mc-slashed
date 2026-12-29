package nekotune.minecraft.slashed.client.logic.effects;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class CrackParticlesLogic {

    public static void addCrackParticles(final BlockPos blockPos, final Direction blockFace) {
        final Minecraft mc = Minecraft.getInstance();
        mc.particleEngine.crack(blockPos, blockFace);
    }

    private CrackParticlesLogic() {
    }
}
