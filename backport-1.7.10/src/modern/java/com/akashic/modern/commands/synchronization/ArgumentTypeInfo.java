package com.akashic.modern.commands.synchronization;

import com.mojang.brigadier.arguments.ArgumentType;

/**
 * Tipo de argumento de comando no registro. No jogo moderno descreve como o argumento viaja até o cliente; aqui a árvore
 * de comandos fica só no servidor, que responde ao Tab, e o registro serve para os nomes.
 */
public interface ArgumentTypeInfo<A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> {
    T unpack(A argument);

    interface Template<A extends ArgumentType<?>> {
        A instantiate();

        ArgumentTypeInfo<A, ?> type();
    }
}
