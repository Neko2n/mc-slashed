package nekotune.minecraft.slashed.client.logic.player;

import java.util.List;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.extension.gui.SlashedCrosshair;
import nekotune.minecraft.slashed.common.core.definition.AttackHitbox;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.mixin.minecraft.client.MinecraftMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Handles determining the target(s) of a player's attack
 * 
 * @see MinecraftMixin#slashed$useAttackHitbox
 * @see ClientChargeAttackLogic
 * @see SlashedCrosshair#renderAttackIndicator
 */
public final class ClientAttackTargetLogic {

    public static @Nullable HitResult get() {
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable HitResult vanilla = minecraft.hitResult;
        final @Nullable LocalPlayer player = minecraft.player;
        if (player == null || vanilla == null)
            return vanilla;

        final @Nullable AttackHitbox hitbox = SlashedPlayer_.get(player).getCurrentAttackHitbox();
        if (hitbox == null)
            return vanilla;

        final List<Entity> targets = hitbox.findTargets(player, 1f);

        // Prioritize the vanilla hitResult if it's an entity caught in the hitbox
        if (vanilla instanceof final EntityHitResult hit
                && (!hitbox.overridesHitscan() || targets.contains(hit.getEntity())))
            return vanilla;

        // Prioritize the vanilla hitResult if it's a block that is closer than the
        // nearest entity in the hitbox
        final Vec3 eye = player.getEyePosition();
        if (!targets.isEmpty()) {
            final Entity nearest = targets.get(0);
            if (vanilla.getType() != HitResult.Type.BLOCK
                    || nearest.getBoundingBox().distanceToSqr(eye) < vanilla.getLocation().distanceToSqr(eye))
                return new EntityHitResult(nearest);
        }
        if (vanilla.getType() != HitResult.Type.ENTITY)
            return vanilla;

        // Return a miss when the vanilla hitResult is an entity that is not in the
        // hitbox, and the hitbox is set to override the hitscan result
        final Vec3 pos = vanilla.getLocation();
        return BlockHitResult.miss(pos, player.getDirection(), BlockPos.containing(pos));
    }

    private ClientAttackTargetLogic() {
    }
}
