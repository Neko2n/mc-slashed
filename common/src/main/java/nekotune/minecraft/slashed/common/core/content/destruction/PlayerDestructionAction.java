package nekotune.minecraft.slashed.common.core.content.destruction;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;

public abstract class PlayerDestructionAction implements IDestructionAction {
    
    @Override
    public boolean validate(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level) {
        if (!(actor instanceof final Player player))
            return false;
        final BlockState state = level.getBlockState(blockPos);
        if (state.isAir() || state.getDestroySpeed(level, blockPos) < 0)
            return false;
        if (player instanceof final ServerPlayer serverPlayer
                && player.blockActionRestricted(level, blockPos,
                        serverPlayer.gameMode.getGameModeForPlayer()))
            return false;
        if (!level.mayInteract(player, blockPos))
            return false;
        if (state.getBlock() instanceof GameMasterBlock && !player.canUseGameMasterBlocks())
            return false;
        final ItemStack held = player.getMainHandItem();
        if (!held.getItem().canAttackBlock(state, level, blockPos, player))
            return false;
        return true;
    }

    @Override
    public final Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final @Nullable Entity actor,
            final BlockGetter blockData) {
        if (actor instanceof final Player player)
            return this.simulate(blockPos, blockFace, player, blockData);
        return List.of();
    }

    protected abstract Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final Player player, final BlockGetter blockData);

    @Override
    public void post(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {
        if (actor instanceof final Player player)
            this.post(blockPos, blockFace, player, level, destruction);
    }

    protected abstract void post(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level,
            final Collection<BlockDestructionData> destruction);
}
