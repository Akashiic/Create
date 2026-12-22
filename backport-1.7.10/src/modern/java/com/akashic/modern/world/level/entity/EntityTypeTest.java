package com.akashic.modern.world.level.entity;

/** Separa de um conjunto de objetos os que são de um tipo. */
public interface EntityTypeTest<B, T extends B> {

    /** @return o mesmo objeto, ou {@code null} se não for do tipo */
    T tryCast(B value);

    Class<? extends B> getBaseClass();

    static <B, T extends B> EntityTypeTest<B, T> forClass(Class<T> type) {
        return new EntityTypeTest<>() {

            @Override
            public T tryCast(B value) {
                return type.isInstance(value) ? type.cast(value) : null;
            }

            @Override
            public Class<? extends B> getBaseClass() {
                return type;
            }
        };
    }
}
