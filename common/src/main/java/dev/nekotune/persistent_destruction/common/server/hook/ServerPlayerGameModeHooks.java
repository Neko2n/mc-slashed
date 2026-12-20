package dev.nekotune.persistent_destruction.common.server.hook;

import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.implementation.PDBlockDestructionService;
import dev.nekotune.persistent_destruction.mixin.minecraft.common.ServerPlayerGameModeMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class ServerPlayerGameModeHooks {

    /**
     * @see ServerPlayerGameModeMixin#persistent_destruction$hookIncrementDestroyProgress
     */
    public static void onIncrementDestroyProgress(final BlockState state, final BlockPos pos,
            final int startTick, final ServerLevel level, final ServerPlayer player) {
        final IBlockDestructionService destruction = PDServerLevel_.get(level).blockDestruction();
        if (destruction instanceof final PDBlockDestructionService slashedDestruction) {
            final float damage = state.getDestroyProgress(player, level, pos);
            slashedDestruction.put(pos, destruction.get(pos).damage() + damage);
        }
    }

    private ServerPlayerGameModeHooks() {
    }
}
