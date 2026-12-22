package com.akashic.modern.nbt;

import java.util.function.Function;

import net.minecraft.nbt.NBTBase;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;

/** Codec para objetos que já sabem se ler e gravar em NBT. */
public final class NbtCodec {

    private NbtCodec() {}

    public static <T> Codec<T> of(Function<NBTBase, T> read, Function<T, ? extends NBTBase> write) {
        return new Codec<>() {

            @Override
            public <O> DataResult<Pair<T, O>> decode(DynamicOps<O> ops, O input) {
                try {
                    T value = read.apply(
                        new Dynamic<>(ops, input).convert(NbtOps.INSTANCE)
                            .getValue());
                    return value == null ? DataResult.error(() -> "Valor inválido: " + input)
                        : DataResult.success(Pair.of(value, ops.empty()));
                } catch (RuntimeException e) {
                    return DataResult.error(() -> "Valor inválido: " + input + " (" + e + ")");
                }
            }

            @Override
            public <O> DataResult<O> encode(T value, DynamicOps<O> ops, O prefix) {
                try {
                    return DataResult.success(
                        new Dynamic<NBTBase>(NbtOps.INSTANCE, write.apply(value)).convert(ops)
                            .getValue());
                } catch (RuntimeException e) {
                    return DataResult.error(e::toString);
                }
            }
        };
    }
}
