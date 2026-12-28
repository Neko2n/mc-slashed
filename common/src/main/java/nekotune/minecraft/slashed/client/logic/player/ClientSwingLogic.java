package nekotune.minecraft.slashed.client.logic.player;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.cracked_api.api.CrackedClientAPI;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.MinecraftMixin;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * @see MinecraftMixin
 */
@ParametersAreNonnullByDefault
public final class ClientSwingLogic {

    public static void run() {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable LocalPlayer player = minecraft.player;
        final @Nullable HitResult hit = minecraft.hitResult;
        if (player == null || hit == null)
            return;

        // Mining blocks
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final PlayerHand swingHand = slashedPlayer.lastSwingHand();
        final @Nullable PlayerHand.Swing activeSwing = swingHand.getActiveSwing();
        if (activeSwing == null) {
            Slashed.LOG.error("ClientSwingLogic: Active swing for player hand {} is null; this should never happen.",
                    swingHand.interactionHand.name());
            return;
        }
        final Item itemInHand = swingHand.getItemInHand().getItem();
        final @Nullable WeaponType weapon = SlashedItem_.get(itemInHand).asWeapon();
        if (weapon != null && hit instanceof final BlockHitResult blockHit
                && !ClientMiningLogic.UseVanillaMining.get()) {
            final IDestructionAction destructionAction = activeSwing.isHeavy
                    ? weapon.destructionActions().heavyAttack()
                    : weapon.destructionActions().attack();
            CrackedClientAPI.localPlayerUseDestructionAction(
                    destructionAction, blockHit.getBlockPos(),
                    blockHit.getDirection());
        }
    }

    private ClientSwingLogic() {
    }
}
