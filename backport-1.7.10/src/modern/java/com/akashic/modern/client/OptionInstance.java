package com.akashic.modern.client;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Uma opção do jogo, lida e escrita no {@code GameSettings} do 1.7.10. */
public final class OptionInstance<T> {

    private final Supplier<T> getter;
    private final Consumer<T> setter;

    public OptionInstance(Supplier<T> getter, Consumer<T> setter) {
        this.getter = getter;
        this.setter = setter;
    }

    public T get() {
        return getter.get();
    }

    public void set(T value) {
        setter.accept(value);
    }
}
