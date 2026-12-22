package com.akashic.modern.neoforged.bus.api;

import java.util.function.Consumer;

/** Entrega eventos a quem se inscreveu. Quem se inscreve em um tipo recebe também os subtipos dele. */
public interface IEventBus {

    /**
     * Inscreve os métodos com {@link SubscribeEvent}: os estáticos, se {@code target} for uma classe, ou os de
     * instância, se for um objeto.
     */
    void register(Object target);

    default <T extends Event> void addListener(EventConsumer<T> consumer) {
        addListener(EventPriority.NORMAL, false, consumer);
    }

    default <T extends Event> void addListener(Class<T> eventType, Consumer<T> consumer) {
        addListener(EventPriority.NORMAL, false, eventType, consumer);
    }

    default <T extends Event> void addListener(EventPriority priority, EventConsumer<T> consumer) {
        addListener(priority, false, consumer);
    }

    default <T extends Event> void addListener(EventPriority priority, Class<T> eventType, Consumer<T> consumer) {
        addListener(priority, false, eventType, consumer);
    }

    default <T extends Event> void addListener(boolean receiveCanceled, EventConsumer<T> consumer) {
        addListener(EventPriority.NORMAL, receiveCanceled, consumer);
    }

    default <T extends Event> void addListener(boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer) {
        addListener(EventPriority.NORMAL, receiveCanceled, eventType, consumer);
    }

    <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, EventConsumer<T> consumer);

    <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType,
        Consumer<T> consumer);

    /** Desfaz {@link #register} ou {@code addListener}, com o mesmo objeto que foi passado lá. */
    void unregister(Object object);

    /** Entrega o evento e o devolve, para quem quer saber o que os ouvintes fizeram com ele. */
    <T extends Event> T post(T event);

    /** Entrega o evento só aos ouvintes de uma prioridade. */
    <T extends Event> T post(EventPriority phase, T event);
}
