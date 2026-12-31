package nekotune.minecraft.slashed.common.core.definition.destruction;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.common.core.event.PlayerDestructionActionEvent;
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
    public final boolean validate(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level) {
        if (!(actor instanceof final Player player))
            return false;
        if (!player.canInteractWithBlock(blockPos, 1.0))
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
        return this.validate(blockPos, blockFace, player, level);
    }
    
    protected abstract boolean validate(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level);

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
    public boolean pre(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {
        if (actor instanceof final Player player) {
            final var event = new PlayerDestructionActionEvent(player, level, blockPos, blockFace);
            event.post();
            if (event.isCanceled())
                return false;
            if (!this.pre(blockPos, blockFace, player, level, destruction))
                return false;
            if (event.getUseBlocks())
                level.getBlockState(blockPos).attack(level, blockPos, player);
            return true;
        }
        return false;
    }
    
    protected abstract boolean pre(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level,
            final Collection<BlockDestructionData> destruction);

    @Override
    public final void post(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {
        if (actor instanceof final Player player) {
            this.post(blockPos, blockFace, player, level, destruction);
        }
    }

    protected abstract void post(final BlockPos blockPos, final Direction blockFace,
            final Player player, final Level level,
            final Collection<BlockDestructionData> destruction);
}
