package com.finallion.graveyard.init;

import java.util.function.Supplier;

public final class RegistryRef<T> implements Supplier<T> {
    private final Supplier<T> supplier;

    public RegistryRef(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    @Override
    public T get() {
        return supplier.get();
    }
}
