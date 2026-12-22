package com.akashic.modern.neoforge.attachment;

import java.util.Optional;
import java.util.function.Supplier;

/** Objeto que carrega dados postos por mods. */
public interface IAttachmentHolder {

    boolean hasAttachments();

    boolean hasData(AttachmentType<?> type);

    default <T> boolean hasData(Supplier<AttachmentType<T>> type) {
        return hasData(type.get());
    }

    /** O dado, criado com o valor padrão se ainda não houver um. */
    <T> T getData(AttachmentType<T> type);

    default <T> T getData(Supplier<AttachmentType<T>> type) {
        return getData(type.get());
    }

    /** O dado, sem criar nada. */
    default <T> Optional<T> getExistingData(AttachmentType<T> type) {
        return hasData(type) ? Optional.of(getData(type)) : Optional.empty();
    }

    default <T> Optional<T> getExistingData(Supplier<AttachmentType<T>> type) {
        return getExistingData(type.get());
    }

    /** @return o dado anterior, ou {@code null} */
    <T> T setData(AttachmentType<T> type, T data);

    default <T> T setData(Supplier<AttachmentType<T>> type, T data) {
        return setData(type.get(), data);
    }

    /** @return o dado retirado, ou {@code null} */
    <T> T removeData(AttachmentType<T> type);

    default <T> T removeData(Supplier<AttachmentType<T>> type) {
        return removeData(type.get());
    }
}
