package com.akashic.modern.neoforge.attachment;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.nbt.NBTBase;

import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.neoforge.common.util.INBTSerializable;
import com.mojang.serialization.Codec;

/** Tipo de dado que um mod põe em entidades. Registre em {@code NeoForgeRegistries.ATTACHMENT_TYPES}. */
public final class AttachmentType<T> {

    /** Faz a cópia de um dado para o jogador que renasce. */
    @FunctionalInterface
    public interface IAttachmentCopyHandler<T> {

        /** @return {@code null} para não copiar */
        T copy(T attachment, IAttachmentHolder holder, HolderLookup.Provider provider);
    }

    final Function<IAttachmentHolder, T> defaultValue;
    final IAttachmentSerializer<?, T> serializer;
    final boolean copyOnDeath;
    final IAttachmentCopyHandler<T> copyHandler;

    private AttachmentType(Builder<T> builder) {
        defaultValue = builder.defaultValue;
        serializer = builder.serializer;
        copyOnDeath = builder.copyOnDeath;
        copyHandler = builder.copyHandler;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValue) {
        return builder(holder -> defaultValue.get());
    }

    public static <T> Builder<T> builder(Function<IAttachmentHolder, T> defaultValue) {
        return new Builder<>(defaultValue);
    }

    /** Para dados que sabem se gravar. */
    public static <S extends NBTBase, T extends INBTSerializable<S>> Builder<T> serializable(Supplier<T> defaultValue) {
        return serializable(holder -> defaultValue.get());
    }

    public static <S extends NBTBase, T extends INBTSerializable<S>> Builder<T> serializable(
        Function<IAttachmentHolder, T> defaultValue) {
        return builder(defaultValue).serialize(new IAttachmentSerializer<S, T>() {

            @Override
            public T read(IAttachmentHolder holder, S tag, HolderLookup.Provider provider) {
                T value = defaultValue.apply(holder);
                value.deserializeNBT(provider, tag);
                return value;
            }

            @Override
            public S write(T attachment, HolderLookup.Provider provider) {
                return attachment.serializeNBT(provider);
            }
        });
    }

    public static final class Builder<T> {

        private final Function<IAttachmentHolder, T> defaultValue;
        private IAttachmentSerializer<?, T> serializer;
        private boolean copyOnDeath;
        private IAttachmentCopyHandler<T> copyHandler;

        private Builder(Function<IAttachmentHolder, T> defaultValue) {
            this.defaultValue = Objects.requireNonNull(defaultValue);
        }

        public Builder<T> serialize(IAttachmentSerializer<?, T> serializer) {
            if (this.serializer != null) throw new IllegalStateException("O dado já tem um jeito de ser gravado");
            this.serializer = Objects.requireNonNull(serializer);
            return this;
        }

        public Builder<T> serialize(Codec<T> codec) {
            return serialize(codec, value -> true);
        }

        public Builder<T> serialize(Codec<T> codec, Predicate<? super T> shouldSerialize) {
            return serialize(new IAttachmentSerializer<NBTBase, T>() {

                @Override
                public T read(IAttachmentHolder holder, NBTBase tag, HolderLookup.Provider provider) {
                    return codec.parse(NbtOps.INSTANCE, tag)
                        .getOrThrow();
                }

                @Override
                public NBTBase write(T attachment, HolderLookup.Provider provider) {
                    return shouldSerialize.test(attachment) ? codec.encodeStart(NbtOps.INSTANCE, attachment)
                        .getOrThrow() : null;
                }
            });
        }

        /** Mantém o dado quando o jogador morre e renasce. */
        public Builder<T> copyOnDeath() {
            if (serializer == null) throw new IllegalStateException("Só dá para copiar dados que são gravados");
            copyOnDeath = true;
            return this;
        }

        public Builder<T> copyHandler(IAttachmentCopyHandler<T> copyHandler) {
            if (serializer == null) throw new IllegalStateException("Só dá para copiar dados que são gravados");
            this.copyHandler = Objects.requireNonNull(copyHandler);
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this);
        }
    }
}
