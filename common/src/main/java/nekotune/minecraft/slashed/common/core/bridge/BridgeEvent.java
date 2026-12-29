package nekotune.minecraft.slashed.common.core.bridge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault 
public final class BridgeEvent<T> {

    private final List<Consumer<T>> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(final Consumer<T> listener) {
        this.listeners.add(listener);
    }

    public void post(final T payload) {
        for (final Consumer<T> listener : this.listeners) {
            listener.accept(payload);
        }
    }
}
