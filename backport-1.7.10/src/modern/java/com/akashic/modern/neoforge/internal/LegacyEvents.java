package com.akashic.modern.neoforge.internal;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Function;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.IEventListener;

/**
 * Liga cada evento do Forge 1.7.10 ao equivalente do jogo moderno. O evento moderno é entregue por partes, uma em cada
 * prioridade do original, e depois de cada parte os dois ficam iguais. Assim os ouvintes do port e os dos outros mods se
 * misturam na ordem das prioridades, e cada lado enxerga o que o outro mudou ou cancelou.
 */
final class LegacyEvents {

    /** Um evento do Forge e o moderno que fala da mesma coisa. O cancelamento é copiado sozinho; o resto é daqui. */
    static class Pair<L extends cpw.mods.fml.common.eventhandler.Event, M extends Event> {

        final L legacy;
        final M modern;
        /** Nasceu do lado moderno. Quem o disparou é que o tira da pilha. */
        private boolean outgoing;

        Pair(L legacy, M modern) {
            this.legacy = legacy;
            this.modern = modern;
        }

        /** Antes de cada prioridade: leva ao evento moderno o que os outros mods mudaram. */
        void push() {}

        /** Depois de cada prioridade: devolve ao evento do Forge o que os ouvintes do port mudaram. */
        void pull() {}

        /** Depois da última prioridade, se quem disparou o evento foi o jogo ou outro mod. */
        void finish() {}

        private void copyCancel() {
            if (modern instanceof ICancellableEvent c && legacy.isCancelable()
                && c.isCanceled() != legacy.isCanceled()) c.setCanceled(legacy.isCanceled());
        }

        private void deliver(EventPriority phase) {
            copyCancel();
            push();
            NeoForge.EVENT_BUS.post(phase, modern);
            if (modern instanceof ICancellableEvent c && legacy.isCancelable()
                && c.isCanceled() != legacy.isCanceled()) legacy.setCanceled(c.isCanceled());
            pull();
        }
    }

    private static final EventPriority[] PHASES = EventPriority.values();
    private static final cpw.mods.fml.common.eventhandler.EventPriority[] LEGACY_PHASES = cpw.mods.fml.common.eventhandler.EventPriority
        .values();
    /** Os que estão sendo entregues agora. Um evento pode disparar outro no meio, então é uma pilha. */
    private static final ThreadLocal<Deque<Pair<?, ?>>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private LegacyEvents() {}

    /**
     * Passa a disparar um evento moderno sempre que {@code type} passar por {@code bus}.
     *
     * @param toModern devolve {@code null} se este caso não existe no jogo moderno
     */
    static <L extends cpw.mods.fml.common.eventhandler.Event> void link(EventBus bus, Class<L> type,
        Function<? super L, ? extends Event> toModern) {
        linkPairs(bus, type, legacy -> {
            Event modern = toModern.apply(legacy);
            return modern == null ? null : new Pair<>(legacy, modern);
        });
    }

    /** Como {@link #link}, para eventos que têm mais a copiar além do cancelamento. */
    static <L extends cpw.mods.fml.common.eventhandler.Event> void linkPairs(EventBus bus, Class<L> type,
        Function<? super L, ? extends Pair<?, ?>> pairs) {
        try {
            // Como o Forge faz ao inscrever um método: a lista de ouvintes só existe depois do primeiro objeto.
            Constructor<L> empty = type.getDeclaredConstructor();
            empty.setAccessible(true);
            Field id = EventBus.class.getDeclaredField("busID");
            id.setAccessible(true);
            for (int i = 0; i < LEGACY_PHASES.length; i++) {
                int phase = i;
                IEventListener listener = event -> deliver(type.cast(event), pairs, phase);
                empty.newInstance()
                    .getListenerList()
                    .register(id.getInt(bus), LEGACY_PHASES[i], listener);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Não foi possível ouvir " + type.getName(), e);
        }
    }

    private static <L extends cpw.mods.fml.common.eventhandler.Event> void deliver(L legacy,
        Function<? super L, ? extends Pair<?, ?>> pairs, int phase) {
        Deque<Pair<?, ?>> stack = STACK.get();
        Pair<?, ?> pair = find(stack, legacy);
        if (pair == null) {
            // Quem não quis o evento na primeira prioridade não é consultado de novo nas outras.
            if (phase != 0) return;
            pair = pairs.apply(legacy);
            if (pair == null) return;
            stack.push(pair);
        }
        boolean last = phase == PHASES.length - 1 && !pair.outgoing;
        try {
            pair.deliver(PHASES[phase]);
            if (last) pair.finish();
        } finally {
            if (last) while (stack.pop() != pair);
        }
    }

    /** Acha o par deste evento. O que estiver acima dele sobrou de uma entrega interrompida por um erro. */
    private static Pair<?, ?> find(Deque<Pair<?, ?>> stack, cpw.mods.fml.common.eventhandler.Event legacy) {
        for (Pair<?, ?> p : stack) if (p.legacy == legacy) {
            while (stack.peek() != p) stack.pop();
            return p;
        }
        return null;
    }

    /**
     * Faz os eventos deste tipo que o port dispara passarem também pelos outros mods.
     *
     * @param pairs cria o evento do Forge; {@code null} se só o port deve recebê-lo
     */
    static <M extends Event & ICancellableEvent> void route(EventBus bus, Class<M> type,
        Function<? super M, ? extends Pair<?, ?>> pairs) {
        ((com.akashic.modern.neoforged.bus.EventBus) NeoForge.EVENT_BUS).route(type, modern -> {
            Pair<?, ?> pair = pairs.apply(modern);
            if (pair == null) return false;
            pair.outgoing = true;
            if (modern.isCanceled()) pair.legacy.setCanceled(true);
            pair.pull();
            Deque<Pair<?, ?>> stack = STACK.get();
            stack.push(pair);
            try {
                bus.post(pair.legacy);
                // O último ouvinte pode ter sido de outro mod.
                pair.copyCancel();
                pair.push();
            } finally {
                while (stack.pop() != pair);
            }
            return true;
        });
    }
}
