package dev.nekotune.slashed.mixin;

@FunctionalInterface
public interface ClassExtensionMixin<T> {
    public T slashed$getExtension();
}
