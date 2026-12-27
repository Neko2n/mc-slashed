package nekotune.minecraft.slashed.mixin;

@FunctionalInterface
public interface ClassExtensionMixin<T> {
    public T slashed$getExtension();
}
