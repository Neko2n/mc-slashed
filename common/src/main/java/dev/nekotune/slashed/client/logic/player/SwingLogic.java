package dev.nekotune.slashed.client.logic.player;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import dev.nekotune.persistent_destruction.api.PersistentDestructionClientAPI;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.MinecraftMixin;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * @see MinecraftMixin
 */
@ParametersAreNonnullByDefault
public final class SwingLogic {

    public static void run() {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable LocalPlayer player = minecraft.player;
        final @Nullable HitResult hit = minecraft.hitResult;
        if (player == null || hit == null)
            return;

        // Mining blocks
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final PlayerHand swingHand = slashedPlayer.lastSwingHand();
        final Item itemInHand = swingHand.getItemInHand().getItem();
        final @Nullable WeaponCapability weapon = SlashedItem_.get(itemInHand).asWeapon();
        if (weapon != null && hit instanceof final BlockHitResult blockHit
                && !MiningLogic.UseVanillaMining.get()) {
            PersistentDestructionClientAPI.localPlayerUseDestructionAction(
                    weapon.destructionAction(), blockHit.getBlockPos());
        }
    }

    private SwingLogic() {
    }
}
