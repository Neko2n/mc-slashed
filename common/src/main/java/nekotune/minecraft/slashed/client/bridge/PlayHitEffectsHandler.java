package nekotune.minecraft.slashed.client.bridge;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel;
import nekotune.minecraft.slashed.client.definition.model.effects.HitEffect;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import net.minecraft.world.level.Level;

public class PlayHitEffectsHandler {
    
    public PlayHitEffectsHandler(final ClientBridges.PlayHitEffectsBridgePayload payload) {
        
        final PlayerHand.Swing swing = payload.swing();
        final @Nullable WeaponType weapon = SlashedItem_.asWeapon(swing.itemInHand);
        if (weapon == null)
            return;

        final @Nullable WeaponTypeModel weaponModel = WeaponTypeModel.get(weapon.location());
        if (weaponModel == null)
            return;

        final HitEffect effect = swing.attack == weapon.heavyAttack()
                ? weaponModel.effects().hit().heavySwing()
                : weaponModel.effects().hit().swing();
        final Level level = payload.player().level();
        // TODO play the hit effect particle and sound
    }
}
