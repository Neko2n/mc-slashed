package dev.nekotune.slashed.client.logic.player;

import javax.annotation.Nullable;

import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.extension.SlashedItem_;
import dev.nekotune.slashed.common.core.extension.player.PlayerHand;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class MiningLogic {

    public static final class UseVanillaMining {

        /**
         * @return What type of mining should be used at the moment of calling.
         */
        public static boolean get() {
            final Minecraft mc = Minecraft.getInstance();
            final @Nullable LocalPlayer player = mc.player;
            if (player == null)
                return true;
            if (player.isCreative())
                return true;
            final PlayerHand mainhand = SlashedPlayer_.get(player).mainhand;
            final @Nullable WeaponCapability weapon = SlashedItem_.get(mainhand.getItemInHand().getItem()).asWeapon();
            if (weapon == null)
                return true;
            return switch (weapon.attackType()) {
                case CHARGE -> false;
                case COOLDOWN -> false;
                case HOLD -> true;
                case SPAM -> true;
            };
        }

        private UseVanillaMining() {
        }
    }

    private MiningLogic() {
    }
}
