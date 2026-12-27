package nekotune.minecraft.slashed.common.core.content.destruction;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import nekotune.minecraft.persistent_destruction.common.core.BlockDestructionData;
import nekotune.minecraft.persistent_destruction.common.core.content.IDestructionAction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

/**
 * Placeholder destruction action representing vanilla mining
 */
public final class VanillaDestructionAction implements IDestructionAction {

    public static final VanillaDestructionAction INSTANCE = new VanillaDestructionAction();

    private static final Collection<BlockDestructionData> EMPTY = List.of();

    @Override
    public Collection<BlockDestructionData> simulate(final BlockPos blockPos, final @Nullable Entity actor) {
        return EMPTY;
    }

    @Override
    public boolean validate(final BlockPos blockPos, final @Nullable Entity actor) {
        return false;
    }

    @Override
    public int rateLimitTicks() {
        return 0;
    }

    private VanillaDestructionAction() {
    }
}
