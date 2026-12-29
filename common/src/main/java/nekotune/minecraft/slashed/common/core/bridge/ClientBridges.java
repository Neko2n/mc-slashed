package nekotune.minecraft.slashed.common.core.bridge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class ClientBridges {

    public static final BridgeEvent<AddCrackParticlesBridgePayload> ADD_CRACK_PARTICLES = new BridgeEvent<>();

    private ClientBridges() {
    }

    public static record AddCrackParticlesBridgePayload(BlockPos blockPos,
            Direction blockFace, int amount) {
    }
}
