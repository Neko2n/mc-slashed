package dev.nekotune.slashed.common.core.content.destruction;

import java.util.Collection;
import java.util.Set;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SingleBlockDestructionAction extends PlayerDestructionAction {

    @Override
    protected Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Player player) {
        final Level level = player.level();
        final BlockState blockState = level.getBlockState(blockPos);
        final float destroyProgress = blockState.getDestroyProgress(player, level, blockPos);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final int ticksBetweenSwings = Mth.ceil(slashedPlayer.mainhand.getCurrentItemAttackStrengthDelay());
        final float damage = destroyProgress * ticksBetweenSwings;
        if (damage > 0f)
            return Set.of(new BlockDestructionData(blockPos, damage));
        return Set.of();
    }

    @Override
    public int rateLimitTicks() {
        return 1;
    }
}
