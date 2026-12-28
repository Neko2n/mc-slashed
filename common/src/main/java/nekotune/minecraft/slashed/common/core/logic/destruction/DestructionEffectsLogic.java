package nekotune.minecraft.slashed.common.core.logic.destruction;

import java.util.Collection;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class DestructionEffectsLogic {

    public static void accept(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {

        final BlockState blockState = level.getBlockState(blockPos);
        final @Nullable Player player = actor instanceof final Player p ? p : null;
        for (final BlockDestructionData blockDestruction : destruction) {
            final BlockPos pos = blockDestruction.pos();
            final BlockState state = level.getBlockState(pos);
            if (state.isAir())
                continue;
            final float damage = blockDestruction.damage();
            final int distanceFromTarget = pos.distManhattan(blockPos);
            final SoundType soundType = state.getSoundType();
            if (distanceFromTarget % 2 == 0
                    || distanceFromTarget <= 2
                    || !soundType.equals(blockState.getSoundType())) {
                level.playSound(player, pos, soundType.getBreakSound(), SoundSource.BLOCKS,
                        soundType.getVolume() * Mth.map(damage, 0f, 1f, 0.5f, 1f),
                        soundType.getPitch() * Mth.map(damage, 0f, 1f, 1.4f, 1f));
            }
            for (final Direction direction : Direction.values()) {
                final BlockState neighbor = level.getBlockState(pos.relative(direction));
                if (neighbor.isSolidRender(level, blockPos))
                    continue;
                if (level.getRandom().nextBoolean())
                    addCrackParticles(level, pos, direction, state);
            }
            if (pos.immutable().equals(blockPos.immutable())) {
                for (int i = 0; i < 6; i++)
                    addCrackParticles(level, pos, blockFace, state);
            }
        }
    }

    /**
     * Derived from {@link ParticleEngine#crack}
     */
    private static void addCrackParticles(final Level level, final BlockPos blockPos,
            final Direction blockFace, final BlockState blockState) {
        if (blockState.getRenderShape() == RenderShape.INVISIBLE
                || !blockState.shouldSpawnTerrainParticles())
            return;
        final RandomSource random = level.getRandom();
        final int i = blockPos.getX();
        final int j = blockPos.getY();
        final int k = blockPos.getZ();
        final float f = 0.1F;
        final AABB aabb = blockState.getShape(level, blockPos).bounds();
        double d0 = (double) i + random.nextDouble() * (aabb.maxX - aabb.minX - (f * 2)) + f + aabb.minX;
        double d1 = (double) j + random.nextDouble() * (aabb.maxY - aabb.minY - (f * 2)) + f + aabb.minY;
        double d2 = (double) k + random.nextDouble() * (aabb.maxZ - aabb.minZ - (f * 2)) + f + aabb.minZ;
        switch (blockFace) {
            case DOWN:
                d1 = (double) j + aabb.minY - f;
                break;
            case UP:
                d1 = (double) j + aabb.maxY + f;
                break;
            case NORTH:
                d2 = (double) k + aabb.minZ - f;
                break;
            case SOUTH:
                d2 = (double) k + aabb.maxZ + f;
                break;
            case WEST:
                d0 = (double) i + aabb.minX - f;
                break;
            case EAST:
                d0 = (double) i + aabb.maxX + f;
                break;
        }
        // .setPower(0.2F).scale(0.6F));
        final var particleOptions = new BlockParticleOption(ParticleTypes.BLOCK, blockState);
        level.addParticle(particleOptions, d0, d1, d2, 0.0, 0.0, 0.0);
    }

    private DestructionEffectsLogic() {
    }
}
