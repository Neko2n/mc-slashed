package nekotune.minecraft.slashed.common.core.logic.destruction;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges.AddCrackParticlesBridgePayload;
import nekotune.minecraft.slashed.common.core.network.payload.CrackParticlesBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.CrackParticlesBroadcastPayload.CrackParticlesForBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public final class DestructionEffectsLogic {

    public static void accept(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {

        final BlockState blockState = level.getBlockState(blockPos);
        final ArrayDeque<CrackParticlesForBlock> particleQueue = new ArrayDeque<>();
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
            final int particlesCount = Mth.ceil(Mth.sqrt(damage) * 10f);
            for (final Direction direction : Direction.values()) {
                final BlockState neighbor = level.getBlockState(pos.relative(direction));
                if (neighbor.isSolidRender(level, blockPos))
                    continue;
                final int count = level.getRandom().nextIntBetweenInclusive(0, Math.max(1, particlesCount / 2));
                particleQueue.add(new CrackParticlesForBlock(count, pos, direction));
            }
            if (pos.immutable().equals(blockPos.immutable())) {
                particleQueue.add(new CrackParticlesForBlock(particlesCount, pos, blockFace));
            }
        }
        if (level.isClientSide()) {
            for (final CrackParticlesForBlock particles : particleQueue) {
                ClientBridges.ADD_CRACK_PARTICLES.post(new AddCrackParticlesBridgePayload(
                        particles.blockPos(), particles.blockFace(), particles.count()));
            }
        } else {
            if (actor != null)
                Platform.get().network().sendToClientsTrackingEntity(actor,
                        new CrackParticlesBroadcastPayload(new HashSet<>(particleQueue)));
        }
    }

    private DestructionEffectsLogic() {
    }
}
