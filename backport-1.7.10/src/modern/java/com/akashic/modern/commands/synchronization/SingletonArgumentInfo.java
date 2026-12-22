package com.akashic.modern.commands.synchronization;

import java.util.function.Supplier;

import com.mojang.brigadier.arguments.ArgumentType;

/** Tipo de argumento sem parâmetros: todos os exemplares são iguais. */
public class SingletonArgumentInfo<A extends ArgumentType<?>>
    implements ArgumentTypeInfo<A, SingletonArgumentInfo<A>.Template> {

    private final Template template;

    private SingletonArgumentInfo(Supplier<A> factory) {
        template = new Template(factory);
    }

    public static <T extends ArgumentType<?>> SingletonArgumentInfo<T> contextFree(Supplier<T> factory) {
        return new SingletonArgumentInfo<>(factory);
    }

    @Override
    public Template unpack(A argument) {
        return template;
    }

    public final class Template implements ArgumentTypeInfo.Template<A> {
        private final Supplier<A> factory;

        private Template(Supplier<A> factory) {
            this.factory = factory;
        }

        @Override
        public A instantiate() {
            return factory.get();
        }

        @Override
        public ArgumentTypeInfo<A, ?> type() {
            return SingletonArgumentInfo.this;
        }
    }
}
