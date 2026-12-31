package nekotune.minecraft.slashed.common.core.event;

public class CancelableEvent {
    
    private boolean isCanceled = false;

    public void setCanceled(final boolean canceled) {
        this.isCanceled = canceled;
    }

    public boolean isCanceled() {
        return this.isCanceled;
    }
}
