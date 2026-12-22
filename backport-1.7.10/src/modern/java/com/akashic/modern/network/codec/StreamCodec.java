package com.akashic.modern.network.codec;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function12;

/** Lê e grava um valor num pacote de rede. */
public interface StreamCodec<B, V> extends StreamDecoder<B, V>, StreamEncoder<B, V> {

    @FunctionalInterface
    interface CodecOperation<B, S, T> {

        StreamCodec<B, T> apply(StreamCodec<B, S> codec);
    }

    static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new StreamCodec<>() {

            @Override
            public V decode(B buffer) {
                return decoder.decode(buffer);
            }

            @Override
            public void encode(B buffer, V value) {
                encoder.encode(buffer, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return of((buffer, value) -> encoder.encode(value, buffer), decoder);
    }

    /** Valor fixo, que não ocupa espaço no pacote. */
    static <B, V> StreamCodec<B, V> unit(V instance) {
        return of((buffer, value) -> {
            if (!value.equals(instance)) throw new IllegalStateException("Esperado " + instance + ", veio " + value);
        }, buffer -> instance);
    }

    static <B, T> StreamCodec<B, T> recursive(Function<StreamCodec<B, T>, StreamCodec<B, T>> definition) {
        return new StreamCodec<>() {

            private StreamCodec<B, T> inner;

            private StreamCodec<B, T> inner() {
                if (inner == null) inner = definition.apply(this);
                return inner;
            }

            @Override
            public T decode(B buffer) {
                return inner().decode(buffer);
            }

            @Override
            public void encode(B buffer, T value) {
                inner().encode(buffer, value);
            }
        };
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        return of((buffer, value) -> encode(buffer, from.apply(value)), buffer -> to.apply(decode(buffer)));
    }

    default <O extends io.netty.buffer.ByteBuf> StreamCodec<O, V> mapStream(Function<O, ? extends B> operation) {
        return of(
            (buffer, value) -> encode(operation.apply(buffer), value),
            buffer -> decode(operation.apply(buffer)));
    }

    /** Escolhe o codec do valor por uma chave gravada antes dele. */
    default <U> StreamCodec<B, U> dispatch(Function<? super U, ? extends V> type,
        Function<? super V, ? extends StreamCodec<? super B, ? extends U>> codec) {
        return new StreamCodec<>() {

            @Override
            public U decode(B buffer) {
                return codec.apply(StreamCodec.this.decode(buffer))
                    .decode(buffer);
            }

            @Override
            @SuppressWarnings("unchecked")
            public void encode(B buffer, U value) {
                V key = type.apply(value);
                StreamCodec.this.encode(buffer, key);
                ((StreamCodec<B, U>) codec.apply(key)).encode(buffer, value);
            }
        };
    }

    @SuppressWarnings("unchecked")
    default <S extends B> StreamCodec<S, V> cast() {
        return (StreamCodec<S, V>) this;
    }

    static <B, C, T1> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1,
        Function<T1, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                return factory.apply(v1);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
            }
        };
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2,
        BiFunction<T1, T2, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                return factory.apply(v1, v2);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3,
        Function3<T1, T2, T3, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                return factory.apply(v1, v2, v3);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4,
        Function4<T1, T2, T3, T4, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                return factory.apply(v1, v2, v3, v4);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5,
        Function5<T1, T2, T3, T4, T5, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6,
        Function6<T1, T2, T3, T4, T5, T6, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7,
        Function7<T1, T2, T3, T4, T5, T6, T7, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                T7 v7 = c7.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
                c7.encode(buffer, g7.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7, StreamCodec<? super B, T8> c8, Function<C, T8> g8,
        Function8<T1, T2, T3, T4, T5, T6, T7, T8, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                T7 v7 = c7.decode(buffer);
                T8 v8 = c8.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7, v8);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
                c7.encode(buffer, g7.apply(value));
                c8.encode(buffer, g8.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7, StreamCodec<? super B, T8> c8, Function<C, T8> g8, StreamCodec<? super B, T9> c9, Function<C, T9> g9,
        Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                T7 v7 = c7.decode(buffer);
                T8 v8 = c8.decode(buffer);
                T9 v9 = c9.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7, v8, v9);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
                c7.encode(buffer, g7.apply(value));
                c8.encode(buffer, g8.apply(value));
                c9.encode(buffer, g9.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7, StreamCodec<? super B, T8> c8, Function<C, T8> g8, StreamCodec<? super B, T9> c9, Function<C, T9> g9, StreamCodec<? super B, T10> c10, Function<C, T10> g10,
        Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                T7 v7 = c7.decode(buffer);
                T8 v8 = c8.decode(buffer);
                T9 v9 = c9.decode(buffer);
                T10 v10 = c10.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
                c7.encode(buffer, g7.apply(value));
                c8.encode(buffer, g8.apply(value));
                c9.encode(buffer, g9.apply(value));
                c10.encode(buffer, g10.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7, StreamCodec<? super B, T8> c8, Function<C, T8> g8, StreamCodec<? super B, T9> c9, Function<C, T9> g9, StreamCodec<? super B, T10> c10, Function<C, T10> g10, StreamCodec<? super B, T11> c11, Function<C, T11> g11,
        Function11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                T7 v7 = c7.decode(buffer);
                T8 v8 = c8.decode(buffer);
                T9 v9 = c9.decode(buffer);
                T10 v10 = c10.decode(buffer);
                T11 v11 = c11.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
                c7.encode(buffer, g7.apply(value));
                c8.encode(buffer, g8.apply(value));
                c9.encode(buffer, g9.apply(value));
                c10.encode(buffer, g10.apply(value));
                c11.encode(buffer, g11.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7, StreamCodec<? super B, T8> c8, Function<C, T8> g8, StreamCodec<? super B, T9> c9, Function<C, T9> g9, StreamCodec<? super B, T10> c10, Function<C, T10> g10, StreamCodec<? super B, T11> c11, Function<C, T11> g11, StreamCodec<? super B, T12> c12, Function<C, T12> g12,
        Function12<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, C> factory) {
        return new StreamCodec<>() {

            @Override
            public C decode(B buffer) {
                T1 v1 = c1.decode(buffer);
                T2 v2 = c2.decode(buffer);
                T3 v3 = c3.decode(buffer);
                T4 v4 = c4.decode(buffer);
                T5 v5 = c5.decode(buffer);
                T6 v6 = c6.decode(buffer);
                T7 v7 = c7.decode(buffer);
                T8 v8 = c8.decode(buffer);
                T9 v9 = c9.decode(buffer);
                T10 v10 = c10.decode(buffer);
                T11 v11 = c11.decode(buffer);
                T12 v12 = c12.decode(buffer);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12);
            }

            @Override
            public void encode(B buffer, C value) {
                c1.encode(buffer, g1.apply(value));
                c2.encode(buffer, g2.apply(value));
                c3.encode(buffer, g3.apply(value));
                c4.encode(buffer, g4.apply(value));
                c5.encode(buffer, g5.apply(value));
                c6.encode(buffer, g6.apply(value));
                c7.encode(buffer, g7.apply(value));
                c8.encode(buffer, g8.apply(value));
                c9.encode(buffer, g9.apply(value));
                c10.encode(buffer, g10.apply(value));
                c11.encode(buffer, g11.apply(value));
                c12.encode(buffer, g12.apply(value));
            }
        };
    }
}
