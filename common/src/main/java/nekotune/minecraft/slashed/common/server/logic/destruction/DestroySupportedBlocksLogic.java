package nekotune.minecraft.slashed.common.server.logic.destruction;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

@ParametersAreNonnullByDefault
public final class DestroySupportedBlocksLogic {

    public static void accept(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {
        final HashSet<BlockPos> queuedToUpdate = new HashSet<>();
        final HashSet<BlockPos> removed = new HashSet<>();
        for (final BlockDestructionData blockDestruction : destruction) {
            final BlockPos pos = blockDestruction.pos();
            removed.add(pos.immutable());
            for (final BlockPos toUpdate : BlockPos.betweenClosed(
                    pos.below().north().east(),
                    pos.above().south().west())) {
                queuedToUpdate.add(toUpdate.immutable());
            }
        }
        final LevelWithout levelWithout = new LevelWithout(level, removed);
        for (final BlockPos pos : queuedToUpdate) {
            final BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getDestroySpeed(level, pos) < 0f)
                continue;
            if (state.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF)
                    .orElse(DoubleBlockHalf.LOWER) == DoubleBlockHalf.UPPER)
                continue;
            if (!state.canSurvive(level, pos) || state.canSurvive(levelWithout, pos))
                continue;
            level.destroyBlock(pos, true, actor);
        }
    }

    private DestroySupportedBlocksLogic() {
    }

    private static record LevelWithout(LevelReader level, Set<BlockPos> removed) implements LevelReader {

        @Override
        public BlockState getBlockState(final BlockPos pos) {
            return this.removed.contains(pos.immutable())
                    ? Blocks.AIR.defaultBlockState()
                    : this.level.getBlockState(pos);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return this.level.getLightEngine();
        }

        @Override
        public float getShade(final Direction direction, final boolean shade) {
            return this.level.getShade(direction, shade);
        }

        @Override
        public BlockEntity getBlockEntity(final BlockPos arg0) {
            return this.level.getBlockEntity(arg0);
        }

        @Override
        public FluidState getFluidState(final BlockPos pos) {
            return this.level.getFluidState(pos);
        }

        @Override
        public List<VoxelShape> getEntityCollisions(final @Nullable Entity arg0, final AABB arg1) {
            return this.level.getEntityCollisions(arg0, arg1);
        }

        @Override
        public WorldBorder getWorldBorder() {
            return this.level.getWorldBorder();
        }

        @Override
        public DimensionType dimensionType() {
            return this.level.dimensionType();
        }

        @Override
        public FeatureFlagSet enabledFeatures() {
            return this.level.enabledFeatures();
        }

        @Override
        public BiomeManager getBiomeManager() {
            return this.level.getBiomeManager();
        }

        @Override
        public ChunkAccess getChunk(final int arg0, final int arg1,
                final ChunkStatus arg2, final boolean arg3) {
            return this.level.getChunk(arg0, arg1, arg2, arg3);
        }

        @Override
        public int getHeight(final Types heightmapType, final int x, final int z) {
            return this.level.getHeight(heightmapType, x, z);
        }

        @Override
        @Deprecated
        public int getSeaLevel() {
            return this.level.getSeaLevel();
        }

        @Override
        public int getSkyDarken() {
            return this.level.getSkyDarken();
        }

        @Override
        public Holder<Biome> getUncachedNoiseBiome(final int x, final int y, final int z) {
            return this.level.getUncachedNoiseBiome(x, y, z);
        }

        @Override
        @Deprecated
        public boolean hasChunk(final int arg0, final int arg1) {
            return this.level.hasChunk(arg0, arg1);
        }

        @Override
        public boolean isClientSide() {
            return this.level.isClientSide();
        }

        @Override
        public RegistryAccess registryAccess() {
            return this.level.registryAccess();
        }
    }
}
