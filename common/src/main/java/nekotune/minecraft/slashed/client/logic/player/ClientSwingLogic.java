package nekotune.minecraft.slashed.client.logic.player;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.cracked_api.api.CrackedClientAPI;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.mixin.minecraft.client.MinecraftMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * @see MinecraftMixin
 */
@ParametersAreNonnullByDefault
public final class ClientSwingLogic {

    public static void accept(final PlayerHand.Swing swing) {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable LocalPlayer player = minecraft.player;
        final @Nullable HitResult hit = minecraft.hitResult;
        if (player == null || hit == null)
            return;
        switch(swing.swingType) {
            case DIG:
                if (hit instanceof final BlockHitResult blockHit
                        && !ClientMiningLogic.UseVanillaMining.get()) {
                    final @Nullable IDestructionAction destructionAction = swing.attack != null
                            ? swing.attack.destruction()
                            : null;
                    if (destructionAction != null) {
                        CrackedClientAPI.localPlayerUseDestructionAction(
                                destructionAction, blockHit.getBlockPos(),
                                blockHit.getDirection());
                    }
                }
                break;
            case ATTACK:
                break;
        }
    }

    private ClientSwingLogic() {
    }
}
