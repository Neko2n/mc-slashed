package nekotune.minecraft.slashed.common.core.content.destruction;

import java.util.Collection;
import java.util.Set;

import nekotune.minecraft.persistent_destruction.common.core.BlockDestructionData;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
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
        float damage = destroyProgress * ticksBetweenSwings / 2f;
        if (damage < 1f && damage > 0.5f)
            damage = Mth.map(damage, 0.5f, 1f, 0.5f, 0.6f);
        if (damage > 0f)
            return Set.of(new BlockDestructionData(blockPos, damage));
        return Set.of();
    }

    @Override
    public int rateLimitTicks() {
        return 1;
    }
}
