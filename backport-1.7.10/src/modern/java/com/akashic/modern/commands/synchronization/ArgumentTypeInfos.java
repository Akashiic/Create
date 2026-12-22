package com.akashic.modern.commands.synchronization;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.brigadier.arguments.ArgumentType;

/** Tipo registrado de cada classe de argumento. */
public class ArgumentTypeInfos {
    private static final Map<Class<?>, ArgumentTypeInfo<?, ?>> BY_CLASS = new ConcurrentHashMap<>();

    public static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>> I registerByClass(
        Class<A> type, I info) {
        BY_CLASS.put(type, info);
        return info;
    }

    public static boolean isClassRecognized(Class<?> type) {
        return BY_CLASS.containsKey(type);
    }
}
