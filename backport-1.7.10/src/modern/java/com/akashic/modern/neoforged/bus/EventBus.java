package com.akashic.modern.neoforged.bus;

import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.EventConsumer;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;

/**
 * Barramento de eventos com as regras do NeoForge. Separado do barramento do Forge 1.7.10 porque aquele exige classes de
 * evento transformadas por ASM, não aceita funções lambda e não distingue eventos do mod dos eventos do jogo.
 */
public final class EventBus implements IEventBus {

    /** Diz se um tipo de evento pode passar por um barramento. */
    @FunctionalInterface
    public interface TypeCheck {

        boolean accepts(Class<?> eventType);
    }

    private static final Logger LOGGER = LogManager.getLogger("Create/EventBus");
    private static final EventPriority[] PRIORITIES = EventPriority.values();
    private static final Listener[] NONE = {};

    /** Desvia um evento que o próprio mod dispara. Devolve {@code false} se for para entregar normalmente. */
    @FunctionalInterface
    public interface Route<T extends Event> {

        boolean deliver(T event);
    }

    private record Listener(Object owner, Consumer<Event> action, boolean receiveCanceled, String description) {}

    /** Ouvintes inscritos num tipo exato, e a lista pronta que junta os dos tipos acima dele. */
    private static final class Listeners {

        final Listeners parent;
        final List<List<Listener>> own = new ArrayList<>();
        volatile Listener[][] byPhase;
        volatile Listener[] all;
        volatile Route<Event> route;

        Listeners(Listeners parent) {
            this.parent = parent;
            for (int i = 0; i < PRIORITIES.length; i++) own.add(new ArrayList<>());
        }

        /** Na mesma prioridade, primeiro quem pediu o tipo exato, depois quem pediu os tipos acima. */
        void collect(int phase, List<Listener> to) {
            to.addAll(own.get(phase));
            if (parent != null) parent.collect(phase, to);
        }
    }

    private final String name;
    private final TypeCheck check;
    private final Map<Class<?>, Listeners> types = new ConcurrentHashMap<>();
    private final Object lock = new Object();

    public EventBus(String name, TypeCheck check) {
        this.name = name;
        this.check = check;
    }

    // Inscrição

    @Override
    public void register(Object target) {
        boolean isStatic = target instanceof Class<?>;
        Class<?> owner = isStatic ? (Class<?>) target : target.getClass();
        synchronized (lock) {
            for (Listeners l : types.values())
                for (List<Listener> phase : l.own) for (Listener old : phase) if (old.owner == target) return;
        }
        int found = 0;
        for (Method method : owner.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(SubscribeEvent.class)) continue;
            if (Modifier.isStatic(method.getModifiers()) != isStatic) throw new IllegalArgumentException(
                "@SubscribeEvent " + method + (isStatic ? " tem de ser estático, porque register() recebeu a classe"
                    : " não pode ser estático, porque register() recebeu um objeto"));
            add(target, isStatic ? null : target, method);
            found++;
        }
        if (found == 0) throw new IllegalArgumentException(owner + " não tem métodos com @SubscribeEvent");
    }

    /** Inscreve um só método estático, para classes que têm métodos dos dois barramentos. */
    public void registerMethod(Method method) {
        if (!Modifier.isStatic(method.getModifiers()))
            throw new IllegalArgumentException("@SubscribeEvent " + method + " tem de ser estático");
        add(method.getDeclaringClass(), null, method);
    }

    private void add(Object owner, Object instance, Method method) {
        SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
        Class<?> type = eventType(method);
        add(
            type,
            annotation.priority(),
            new Listener(owner, bind(instance, method), annotation.receiveCanceled(), method.toString()));
    }

    /** Evento que um método com {@link SubscribeEvent} recebe. */
    public static Class<?> eventType(Method method) {
        Class<?>[] parameters = method.getParameterTypes();
        if (parameters.length != 1 || !Event.class.isAssignableFrom(parameters[0]))
            throw new IllegalArgumentException("@SubscribeEvent " + method + " tem de receber um evento, e só ele");
        return parameters[0];
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled,
        EventConsumer<T> consumer) {
        addListener(priority, receiveCanceled, (Class<T>) eventType(consumer), consumer);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType,
        Consumer<T> consumer) {
        add(
            eventType,
            priority,
            new Listener(consumer, (Consumer<Event>) (Consumer<?>) consumer, receiveCanceled, consumer.toString()));
    }

    private void add(Class<?> type, EventPriority priority, Listener listener) {
        if (Modifier.isAbstract(type.getModifiers())) throw new IllegalArgumentException(
            "Ninguém dispara " + type.getName() + ", que é abstrata; inscreva-se em um dos subtipos");
        synchronized (lock) {
            of(type).own.get(priority.ordinal())
                .add(listener);
            forgetLists();
        }
    }

    @Override
    public void unregister(Object object) {
        synchronized (lock) {
            boolean changed = false;
            for (Listeners l : types.values())
                for (List<Listener> phase : l.own) changed |= phase.removeIf(x -> x.owner == object);
            if (changed) forgetLists();
        }
    }

    private void forgetLists() {
        for (Listeners l : types.values()) {
            l.byPhase = null;
            l.all = null;
        }
    }

    // Entrega

    /**
     * Faz {@link #post(Event)} passar os eventos deste tipo exato por {@code route}, que os leva a outro barramento. Quem
     * recebe de volta entrega por prioridade, com {@link #post(EventPriority, Event)}, que não é desviado.
     */
    @SuppressWarnings("unchecked")
    public <T extends Event> void route(Class<T> type, Route<? super T> route) {
        of(type).route = (Route<Event>) (Route<?>) route;
    }

    @Override
    public <T extends Event> T post(T event) {
        Listeners listeners = of(event.getClass());
        Route<Event> route = listeners.route;
        if (route != null && route.deliver(event)) return event;
        Listener[] all = listeners.all;
        if (all == null) all = build(listeners)[PRIORITIES.length];
        deliver(event, all);
        return event;
    }

    @Override
    public <T extends Event> T post(EventPriority phase, T event) {
        Listeners listeners = of(event.getClass());
        Listener[][] byPhase = listeners.byPhase;
        if (byPhase == null) byPhase = build(listeners);
        deliver(event, byPhase[phase.ordinal()]);
        return event;
    }

    private void deliver(Event event, Listener[] listeners) {
        ICancellableEvent cancellable = event instanceof ICancellableEvent c ? c : null;
        for (Listener listener : listeners) {
            if (cancellable != null && !listener.receiveCanceled && cancellable.isCanceled()) continue;
            try {
                listener.action.accept(event);
            } catch (Throwable e) {
                LOGGER.error(
                    "Erro no barramento {} ao entregar {} a {}: {}",
                    name,
                    event.getClass()
                        .getName(),
                    listener.description,
                    e.toString());
                throw e;
            }
        }
    }

    /** Monta as listas prontas. A última posição junta todas as prioridades. */
    private Listener[][] build(Listeners listeners) {
        synchronized (lock) {
            Listener[][] built = new Listener[PRIORITIES.length + 1][];
            List<Listener> all = new ArrayList<>();
            for (int i = 0; i < PRIORITIES.length; i++) {
                List<Listener> phase = new ArrayList<>();
                listeners.collect(i, phase);
                built[i] = phase.toArray(NONE);
                all.addAll(phase);
            }
            built[PRIORITIES.length] = all.toArray(NONE);
            listeners.byPhase = built;
            listeners.all = built[PRIORITIES.length];
            return built;
        }
    }

    private Listeners of(Class<?> type) {
        Listeners found = types.get(type);
        if (found != null) return found;
        if (type != Event.class && !check.accepts(type))
            throw new IllegalArgumentException(type.getName() + " não passa pelo barramento " + name);
        synchronized (lock) {
            found = types.get(type);
            if (found == null) {
                // Um tipo intermediário pode não ser aceito aqui e ainda assim ter subtipos que são.
                found = new Listeners(type == Event.class ? null : parentOf(type));
                types.put(type, found);
            }
            return found;
        }
    }

    private Listeners parentOf(Class<?> type) {
        Class<?> parent = type.getSuperclass();
        while (parent != Event.class && !check.accepts(parent)) parent = parent.getSuperclass();
        return of(parent);
    }

    // Reflexão

    /** Transforma o método numa função, que o Java otimiza como uma chamada comum. */
    @SuppressWarnings("unchecked")
    private static Consumer<Event> bind(Object target, Method method) {
        try {
            Class<?> owner = method.getDeclaringClass();
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(owner, MethodHandles.lookup());
            MethodHandle handle = lookup.unreflect(method);
            MethodType actual = MethodType.methodType(void.class, method.getParameterTypes()[0]);
            MethodType erased = MethodType.methodType(void.class, Object.class);
            MethodType factory = target == null ? MethodType.methodType(Consumer.class)
                : MethodType.methodType(Consumer.class, owner);
            MethodHandle maker = LambdaMetafactory.metafactory(lookup, "accept", factory, erased, handle, actual)
                .getTarget();
            return (Consumer<Event>) (target == null ? maker.invoke() : maker.invoke(target));
        } catch (Throwable e) {
            throw new IllegalStateException("Não foi possível inscrever " + method, e);
        }
    }

    /** Tipo de evento que a função recebe. */
    private static Class<?> eventType(EventConsumer<?> consumer) {
        Class<?> type = consumer.getClass();
        try {
            if (type.isSynthetic()) {
                Method replace = type.getDeclaredMethod("writeReplace");
                replace.setAccessible(true);
                SerializedLambda lambda = (SerializedLambda) replace.invoke(consumer);
                return MethodType
                    .fromMethodDescriptorString(lambda.getInstantiatedMethodType(), type.getClassLoader())
                    .parameterType(0);
            }
            for (Type i : type.getGenericInterfaces())
                if (i instanceof ParameterizedType p && p.getRawType() == EventConsumer.class
                    && p.getActualTypeArguments()[0] instanceof Class<?> c) return c;
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Tipo de evento desconhecido em " + type.getName(), e);
        }
        throw new IllegalArgumentException(
            "Tipo de evento desconhecido em " + type.getName() + "; use addListener(Class, Consumer)");
    }

    @Override
    public String toString() {
        return "EventBus[" + name + "]";
    }
}
