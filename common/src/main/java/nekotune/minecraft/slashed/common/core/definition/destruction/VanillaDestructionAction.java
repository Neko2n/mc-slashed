package nekotune.minecraft.slashed.common.core.definition.destruction;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

/**
 * Placeholder destruction action representing vanilla mining
 */
public final class VanillaDestructionAction implements IDestructionAction {

    public static final VanillaDestructionAction INSTANCE = new VanillaDestructionAction();

    private static final Collection<BlockDestructionData> EMPTY = List.of();

    @Override
    public Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final @Nullable Entity actor,
            final BlockGetter blockData) {
        return EMPTY;
    }

    @Override
    public boolean validate(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level) {
        return false;
    }

    @Override
    public boolean pre(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {
        return true;
    }

    @Override
    public void post(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction) {
    }

    @Override
    public int rateLimitTicks() {
        return 0;
    }

    private VanillaDestructionAction() {
    }
}
