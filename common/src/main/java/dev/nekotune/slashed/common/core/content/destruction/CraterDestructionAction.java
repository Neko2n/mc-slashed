package dev.nekotune.slashed.common.core.content.destruction;

import java.util.Collection;
import java.util.HashSet;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CraterDestructionAction extends PlayerDestructionAction {

    private static final int RADIUS = 1;
    private static final float FALLOFF_DISTANCE = RADIUS + 1f;

    @Override
    protected Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Player player) {
        final Level level = player.level();
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final int ticksBetweenSwings = Mth.ceil(slashedPlayer.mainhand.getCurrentItemAttackStrengthDelay());
        final HashSet<BlockDestructionData> destruction = new HashSet<>();
        for (final BlockPos pos : BlockPos.betweenClosed(
                blockPos.offset(-RADIUS, -RADIUS, -RADIUS),
                blockPos.offset(RADIUS, RADIUS, RADIUS))) {
            final double distance = Math.sqrt(pos.distSqr(blockPos));
            if (distance > RADIUS)
                continue;
            final BlockState blockState = level.getBlockState(pos);
            final float destroyProgress = blockState.getDestroyProgress(player, level, pos);
            final float falloff = 1f - (float) distance / FALLOFF_DISTANCE;
            final float damage = destroyProgress * ticksBetweenSwings * falloff / 2f;
            if (damage > 0f)
                destruction.add(new BlockDestructionData(pos, damage));
        }
        return destruction;
    }

    @Override
    public int rateLimitTicks() {
        return 10;
    }
}
