package nekotune.minecraft.slashed.common.core.event;

import java.util.LinkedHashSet;

import nekotune.minecraft.slashed.common.core.definition.destruction.PlayerDestructionAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * @see PlayerDestructionAction#pre
 */
public final class PlayerDestructionActionEvent extends CancelableEvent {

    private static final LinkedHashSet<Listener> listeners = new LinkedHashSet<>();

    public void post() {
        this.setCanceled(false);
        for (final Listener listener : listeners) {
            listener.accept(this);
            if (this.isCanceled())
                return;
        }
    }

    public static void subscribe(final Listener listener) {
        listeners.add(listener);
    }

    public final Player player;
    public final Level level;
    public final BlockPos blockPos;
    public final Direction blockFace;
    private boolean useBlocks = true;

    public PlayerDestructionActionEvent(final Player player, final Level level,
            final BlockPos blockPos, final Direction blockFace) {
        this.player = player;
        this.level = level;
        this.blockPos = blockPos;
        this.blockFace = blockFace;
    }

    public void setUseBlocks(final boolean useBlocks) {
        this.useBlocks = useBlocks;
    }

    public boolean getUseBlocks() {
        return this.useBlocks;
    }

    @FunctionalInterface
    public static interface Listener {

        public void accept(final PlayerDestructionActionEvent event);
    }
}
