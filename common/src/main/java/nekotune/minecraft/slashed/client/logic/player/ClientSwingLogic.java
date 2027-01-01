package nekotune.minecraft.slashed.client.logic.player;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.cracked_api.api.CrackedClientAPI;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.client.extension.debug.SlashedDebugRenderer_;
import nekotune.minecraft.slashed.common.core.definition.AttackHitbox;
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
    
    private static final int DEBUG_HITBOX_HIT_COLOR = 0xAAFF0000;
    private static final int DEBUG_HITBOX_MISS_COLOR = 0xAAFFFF00;

    public static void accept(final PlayerHand.Swing swing) {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable LocalPlayer player = minecraft.player;
        final @Nullable HitResult hit = minecraft.hitResult;
        if (player == null || hit == null)
            return;
        switch (swing.swingType) {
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

                // Render debug overlay for hitboxes
                final @Nullable AttackHitbox hitbox = swing.attack != null
                        ? swing.attack.hitbox()
                        : null;
                if (hitbox != null) {
                    // TODO config setting for the length that hitbox debugs should linger
                    SlashedDebugRenderer_.get(minecraft.debugRenderer).attackHitboxRenderer
                            .add(hitbox, player, DEBUG_HITBOX_HIT_COLOR, DEBUG_HITBOX_MISS_COLOR, 100L);
                }
                break;
        }
    }

    private ClientSwingLogic() {
    }
}
