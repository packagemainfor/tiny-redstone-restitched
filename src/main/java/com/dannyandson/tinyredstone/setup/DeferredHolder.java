package com.dannyandson.tinyredstone.setup;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/** Minimal stand-in for NeoForge's DeferredHolder so existing .get() call sites stay unchanged. */
public final class DeferredHolder<T, V extends T> {
    private final Supplier<V> factory;
    private V value;

    DeferredHolder(ResourceLocation id, Registry<T> registry, Supplier<V> supplier) {
        this.factory = () -> {
            V created = supplier.get();
            Registry.register(registry, id, created);
            return created;
        };
    }

    public V get() {
        if (value == null) value = factory.get();
        return value;
    }
}
