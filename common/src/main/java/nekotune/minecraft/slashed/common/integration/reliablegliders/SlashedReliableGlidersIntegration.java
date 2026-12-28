package nekotune.minecraft.slashed.common.integration.reliablegliders;

import com.evandev.reliable_gliders.api.GlidingState;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public final class SlashedReliableGlidersIntegration {

    public static boolean canUseHand(final Player player, final InteractionHand hand) {
        return GlidingState.canUseHand(player, hand);
    }

    private SlashedReliableGlidersIntegration() {
    }
}
