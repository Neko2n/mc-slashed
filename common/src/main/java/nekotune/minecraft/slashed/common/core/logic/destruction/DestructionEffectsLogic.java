package nekotune.minecraft.slashed.common.core.logic.destruction;

import java.util.Collection;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class DestructionEffectsLogic {

    public static void accept(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Collection<BlockDestructionData> destruction) {
        
        // TODO Play particles and sounds
        final @Nullable Player player = actor instanceof final Player p ? p : null;
    }

    private DestructionEffectsLogic() {
    }
}
