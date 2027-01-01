package nekotune.minecraft.slashed.client.bridge;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponEffects.SwingEffects.SwingEffectSet;
import nekotune.minecraft.slashed.client.definition.model.effects.SwingEffect;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import net.minecraft.world.level.Level;

public class PlaySwingEffectsHandler {
    
    public PlaySwingEffectsHandler(final ClientBridges.PlaySwingEffectsBridgePayload payload) {

        final PlayerHand.Swing swing = payload.swing();
        final @Nullable WeaponType weapon = SlashedItem_.asWeapon(swing.itemInHand);
        if (weapon == null)
            return;

        final @Nullable WeaponTypeModel weaponModel = WeaponTypeModel.get(weapon.location());
        if (weaponModel == null)
            return;

        final SwingEffectSet swingEffects = switch(swing.swingType) {
            case ATTACK -> weaponModel.effects().swing().attack();
            case DIG -> weaponModel.effects().swing().dig();
        };
        final SwingEffect effect = swing.attack == weapon.heavyAttack()
                ? swingEffects.heavySwing()
                : swingEffects.swing();
        final Level level = payload.player().level();
        // TODO play the swing effect particle and sound
    }
}
