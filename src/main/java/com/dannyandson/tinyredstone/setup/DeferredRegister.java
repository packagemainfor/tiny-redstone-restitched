package com.dannyandson.tinyredstone.setup;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;

/** Minimal stand-in for NeoForge's DeferredRegister, registering on first .get(). */
public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String modid;
    private final Collection<DeferredHolder<T, ?>> entries = new ArrayList<>();

    private DeferredRegister(Registry<T> registry, String modid) {
        this.registry = registry;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modid) {
        return new DeferredRegister<>(registry, modid);
    }

    public <V extends T> DeferredHolder<T, V> register(String name, Supplier<V> supplier) {
        DeferredHolder<T, V> holder = new DeferredHolder<>(
                ResourceLocation.fromNamespaceAndPath(modid, name), registry, supplier);
        entries.add(holder);
        return holder;
    }

    public void register() {
        entries.forEach(DeferredHolder::get);
    }

    public Collection<DeferredHolder<T, ?>> getEntries() {
        return entries;
    }
}
