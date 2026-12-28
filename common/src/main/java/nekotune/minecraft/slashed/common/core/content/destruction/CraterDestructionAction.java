package nekotune.minecraft.slashed.common.core.content.destruction;

import java.util.Collection;
import java.util.HashSet;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.logic.destruction.DestructionEffectsLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CraterDestructionAction extends PlayerDestructionAction {

    private final int radius;
    private final float falloffDistance;

    public CraterDestructionAction(final int radius) {
        this.radius = radius;
        this.falloffDistance = radius + 1f;
    }

    @Override
    protected Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final Player player) {
        final Level level = player.level();
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final int ticksBetweenSwings = Mth.ceil(slashedPlayer.mainhand.getCurrentItemAttackStrengthDelay());
        final HashSet<BlockDestructionData> destruction = new HashSet<>();
        for (final BlockPos pos : BlockPos.betweenClosed(
                blockPos.offset(-this.radius, -this.radius, -this.radius),
                blockPos.offset(this.radius, this.radius, this.radius))) {
            final double distance = Math.sqrt(pos.distSqr(blockPos));
            if (distance > this.radius)
                continue;
            final BlockState blockState = level.getBlockState(pos);
            final float destroyProgress = blockState.getDestroyProgress(player, level, pos);
            final float falloff = 1f - (float) distance / falloffDistance;
            float damage = destroyProgress * ticksBetweenSwings * falloff / 2f;
            if (damage < 1f && damage > 0.5f)
                damage = Mth.map(damage, 0.5f, 1f, 0.5f, 0.7f);
            if (damage > 0f)
                destruction.add(new BlockDestructionData(pos, damage));
        }
        return destruction;
    }

    @Override
    protected void post(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Collection<BlockDestructionData> destruction) {
        DestructionEffectsLogic.accept(blockPos, blockFace, player, destruction);
    }

    @Override
    public int rateLimitTicks() {
        return 10;
    }
}
