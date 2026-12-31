package nekotune.minecraft.slashed.common.core.definition.destruction;

import java.util.Collection;
import java.util.Set;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.logic.destruction.DestructionEffectsLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SingleBlockDestructionAction extends PlayerDestructionAction {

    private final float multiplier;

    public SingleBlockDestructionAction(final float multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    protected Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final Player player, final BlockGetter blockData) {
        final BlockState blockState = blockData.getBlockState(blockPos);
        final float destroyProgress = blockState.getDestroyProgress(player, blockData, blockPos);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final int ticksBetweenSwings = Mth.ceil(slashedPlayer.mainhand.getCurrentItemAttackStrengthDelay());
        float damage = destroyProgress * ticksBetweenSwings / 2f;
        damage = Math.clamp(damage * this.multiplier, 0f, 1f);
        if (damage < 1f && damage > 0.5f)
            damage = Mth.map(damage, 0.5f, 1f, 0.5f, 0.6f);
        if (damage > 0f)
            return Set.of(new BlockDestructionData(blockPos, damage));
        return Set.of();
    }
    
    @Override
    protected boolean pre(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level,
            final Collection<BlockDestructionData> destruction) {
        return true;
    }

    @Override
    protected void post(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level,
            final Collection<BlockDestructionData> destruction) {
        DestructionEffectsLogic.accept(blockPos, blockFace, player, level, destruction);
    }

    @Override
    public int rateLimitTicks() {
        return 1;
    }

    @Override
    protected boolean validate(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level) {
        return true;
    }
}
