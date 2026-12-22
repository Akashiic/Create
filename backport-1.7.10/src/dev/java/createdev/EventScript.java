package createdev;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.Consumer;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforged.bus.api.Event;

/** Roteiro de conferência dos eventos: passos com uma pausa depois de cada um, ouvintes temporários e a contagem. */
abstract class EventScript {

    private record Step(int pause, Runnable action) {}

    private final Deque<Step> steps = new ArrayDeque<>();
    private int wait;
    private int passed;
    private int failed;

    final void tick() {
        while (!steps.isEmpty() && wait-- <= 0) {
            Step step = steps.poll();
            try {
                step.action.run();
            } catch (Throwable e) {
                e.printStackTrace();
                fail("um passo quebrou: " + e);
            }
            wait = step.pause;
            if (!steps.isEmpty()) continue;
            System.out.println("CREATEDEV eventos: " + passed + " certos, " + failed + " errados");
            finished();
        }
    }

    /** Depois do último passo. */
    void finished() {}

    final void step(int waitAfter, Runnable action) {
        steps.add(new Step(waitAfter, action));
    }

    final void check(String what, boolean right) {
        if (right) passed++;
        else fail(what);
    }

    private void fail(String what) {
        failed++;
        System.out.println("CREATEDEV evento ERRADO: " + what);
    }

    final void same(String what, Object expected, Object got) {
        check(what + ": esperado " + expected + ", veio " + got, Objects.equals(expected, got));
    }

    /** Um ouvinte que o roteiro liga e desliga, e que conta quantas vezes foi chamado. */
    static final class Probe<E extends Event> {

        private final Consumer<E> listener;
        int calls;
        E last;

        Probe(Class<E> type, Consumer<E> reaction) {
            listener = e -> {
                calls++;
                last = e;
                reaction.accept(e);
            };
            NeoForge.EVENT_BUS.addListener(type, listener);
        }

        void close() {
            NeoForge.EVENT_BUS.unregister(listener);
        }
    }

    final <E extends Event> Probe<E> probe(Class<E> type, Consumer<E> reaction) {
        return new Probe<>(type, reaction);
    }
}
