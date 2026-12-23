package dev.nekotune.slashed.client.extension;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import dev.nekotune.persistent_destruction.api.PersistentDestructionClientAPI;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import dev.nekotune.slashed.mixin.ClassExtensionMixin;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;

@ParametersAreNonnullByDefault
public final class SlashedLocalPlayer_ extends SlashedPlayer_ {

    /**
     * Returns the extension associated with the local player.
     * 
     * @param player The local player
     * @return SlashedLocalPlayer_ extension for the local player
     */
    @SuppressWarnings("unchecked")
    public static SlashedPlayer_ get(final LocalPlayer player) {
        return ((ClassExtensionMixin<SlashedLocalPlayer_>) player).slashed$getExtension();
    }

    public SlashedLocalPlayer_(final Player player, final SynchedData synchedData) {
        super(player, synchedData);
    }

    @Override
    protected void onSwingAtBlock(final PlayerHand swingHand, final BlockHitResult blockHit) {
        super.onSwingAtBlock(swingHand, blockHit);

        final Item itemInHand = swingHand.getItemInHand().getItem();
        final @Nullable WeaponCapability weapon = SlashedItem_.get(itemInHand).asWeapon();
        if (weapon == null)
            return;

        PersistentDestructionClientAPI.localPlayerUseDestructionAction(
                weapon.destructionAction(), blockHit.getBlockPos());
    }
}
