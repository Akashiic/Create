package com.akashic.modern.network.syncher;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;

/** Como um valor sincronizado de entidade vai pela rede. */
public interface EntityDataSerializer<T> {

    StreamCodec<? super RegistryFriendlyByteBuf, T> codec();

    /** Cópia que não muda quando quem guardou o valor mexe no dele. */
    T copy(T value);

    default EntityDataAccessor<T> createAccessor(int id) {
        return new EntityDataAccessor<>(id, this);
    }

    /** Para valores que nunca mudam por dentro. */
    static <T> EntityDataSerializer<T> forValueType(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return (ForValueType<T>) () -> codec;
    }

    interface ForValueType<T> extends EntityDataSerializer<T> {

        @Override
        default T copy(T value) {
            return value;
        }
    }
}
