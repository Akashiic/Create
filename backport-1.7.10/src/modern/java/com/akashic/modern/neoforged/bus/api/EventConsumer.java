package com.akashic.modern.neoforged.bus.api;

import java.io.Serializable;
import java.util.function.Consumer;

/**
 * Função que recebe um evento. É {@link Serializable} só porque isso faz o Java guardar o tipo do parâmetro das funções
 * lambda, que de outro modo se perde; o barramento o lê para saber que evento a função quer.
 */
@FunctionalInterface
public interface EventConsumer<T extends Event> extends Consumer<T>, Serializable {}
