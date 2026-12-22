package com.akashic.modern.commands;

import com.akashic.modern.network.chat.Component;

/** Quem recebe as respostas de um comando. */
public interface CommandSource {

    CommandSource NULL = message -> {};

    void sendSystemMessage(Component message);

    default boolean acceptsSuccess() {
        return this != NULL;
    }

    default boolean acceptsFailure() {
        return this != NULL;
    }
}
