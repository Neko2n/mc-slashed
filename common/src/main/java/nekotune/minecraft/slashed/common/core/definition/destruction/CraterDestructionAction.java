package nekotune.minecraft.slashed.common.core.definition.destruction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.logic.destruction.DestructionEffectsLogic;
import nekotune.minecraft.slashed.common.server.logic.destruction.DestroySupportedBlocksLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CraterDestructionAction extends PlayerDestructionAction {

    private final float multiplier;
    private final int radius;
    private final float falloffDistance;

    public CraterDestructionAction(final float multiplier, final int radius) {
        this.multiplier = multiplier;
        this.radius = radius;
        this.falloffDistance = radius + 1f;
    }

    @Override
    protected Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final Player player, final BlockGetter blockData) {
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final int ticksBetweenSwings = Mth.ceil(slashedPlayer.mainhand.getCurrentItemAttackStrengthDelay());
        final BlockState blockState = blockData.getBlockState(blockPos);

        final float blockStrength = blockState.getDestroySpeed(blockData, blockPos);
        if (blockStrength == 0f || blockState.canBeReplaced()) {
            return Set.of(new BlockDestructionData(blockPos, getDamageFor(
                    blockState.getDestroyProgress(player, blockData, blockPos),
                    ticksBetweenSwings, this.multiplier)));
        }

        return getCrater(blockData, blockPos, blockFace.getOpposite(), ticksBetweenSwings, player);
    }

    private Collection<BlockDestructionData> getCrater(final BlockGetter blockData,
            final BlockPos origin, final Direction direction,
            final int ticksBetweenSwings, final Player player) {
        final BlockState originState = blockData.getBlockState(origin);
        final ItemStack mainhandStack = player.getMainHandItem();
        final @Nullable Tool mainhandTool = mainhandStack.get(DataComponents.TOOL);
        final boolean hasOptimalTool = mainhandTool != null
                && mainhandTool.getMiningSpeed(originState) > mainhandTool.defaultMiningSpeed();
        final float adjustedRadius = hasOptimalTool
                ? this.radius
                : Math.max(0, this.radius / 2f);

        final List<BlockDestructionData> destruction = new ArrayList<>();
        final Set<BlockPos> visited = new HashSet<>();
        final PriorityQueue<SimulationStep> queue = new PriorityQueue<>(
                Comparator.comparingDouble(SimulationStep::depth));
        final Block originBlock = originState.getBlock();
        final Direction.Axis axis = direction.getAxis();
        queue.add(new SimulationStep(origin.immutable(), 0));

        while (!queue.isEmpty()) {
            final SimulationStep step = queue.remove();
            final BlockPos pos = step.pos();
            if (!visited.add(pos))
                continue;

            final BlockState state = blockData.getBlockState(pos);
            if (state.isAir())
                continue;
            if (!state.is(originBlock)
                    && (state.is(BlockTags.LEAVES)
                            || state.canBeReplaced()
                            || state.getDestroySpeed(blockData, pos) == 0f))
                continue;

            final float falloff = 1f - step.depth() / this.falloffDistance;
            final float depthMultiplier = Mth.map(step.depth() / adjustedRadius, 0f, 1f, 1f, 0.1f);
            final float damage = getDamageFor(state.getDestroyProgress(player, blockData, pos),
                    ticksBetweenSwings, this.multiplier * falloff * depthMultiplier);
            if (damage <= 0f || (step.depth() > 1f && damage < 0.1f))
                continue;
            destruction.add(new BlockDestructionData(pos, damage));

            for (final BlockPos adjacent : BlockPos.betweenClosed(
                    pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (visited.contains(adjacent))
                    continue;
                final int zDist = (adjacent.get(axis) - origin.get(axis))
                        * direction.getAxisDirection().getStep();
                final float strength = blockData.getBlockState(adjacent)
                        .getDestroySpeed(blockData, adjacent);

                final double distance = Math.sqrt(adjacent.distSqr(pos));
                float depth = step.depth() + (float) distance;
                if (strength <= 0.5f)
                    depth += 0.5f; // Weaker blocks absorb more of the destruction
                if (zDist < 0)
                    depth += 0.5f; // Moving opposite to direction costs more
                if (depth <= adjustedRadius)
                    queue.add(new SimulationStep(adjacent.immutable(), depth));
            }
        }
        return destruction;
    }

    private static float getDamageFor(final float destroyProgress, final int ticksBetweenSwings,
            final float multiplier) {
        float damage = destroyProgress * ticksBetweenSwings / 2f;
        damage = Math.clamp(damage * multiplier, 0f, 1f);
        if (damage < 1f && damage > 0.5f)
            damage = Mth.map(damage, 0.5f, 1f, 0.5f, 0.7f);
        return damage;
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
        if (!level.isClientSide())
            DestroySupportedBlocksLogic.accept(blockPos, blockFace, player, level, destruction);
    }

    @Override
    public int rateLimitTicks() {
        return 2;
    }

    private static record SimulationStep(BlockPos pos, float depth) {
    }

    @Override
    protected boolean validate(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level) {
        return true;
    }
}
