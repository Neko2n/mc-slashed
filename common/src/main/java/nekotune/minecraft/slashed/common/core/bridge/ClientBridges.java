package nekotune.minecraft.slashed.common.core.bridge;

import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class ClientBridges {

    public static final BridgeEvent<AddCrackParticlesBridgePayload> ADD_CRACK_PARTICLES = new BridgeEvent<>();

    public static final BridgeEvent<NotifyBlockAttackBridgePayload> NOTIFY_BLOCK_ATTACK = new BridgeEvent<>();

    public static final BridgeEvent<PlaySwingEffectsBridgePayload> PLAY_SWING_EFFECTS = new BridgeEvent<>();

    public static final BridgeEvent<PlayHitEffectsBridgePayload> PLAY_HIT_EFFECTS = new BridgeEvent<>();

    private ClientBridges() {
    }

    public static record AddCrackParticlesBridgePayload(BlockPos blockPos,
            Direction blockFace, int amount) {
    }

    public static record NotifyBlockAttackBridgePayload(BlockPos blockPos, Direction blockFace) {
    }

    public static record PlaySwingEffectsBridgePayload(Player player,
            PlayerHand.Swing swing, boolean isFlippedDirection) {
    }

    public static record PlayHitEffectsBridgePayload(Player player,
            PlayerHand.Swing swing, Entity hitEntity) {
    }
}
