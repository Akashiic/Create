package dev.engine_room.flywheel.lib.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.akashic.modern.client.model.ModelManager;

/** Guarda valores calculados até os recursos serem recarregados. */
public final class RendererReloadCache<T, U> implements Function<T, U> {

    private final Function<T, U> factory;
    private final Map<T, U> values = new ConcurrentHashMap<>();
    private int generation = -1;

    public RendererReloadCache(Function<T, U> factory) {
        this.factory = factory;
    }

    public U get(T key) {
        int now = ModelManager.INSTANCE.generation();
        if (generation != now) {
            values.clear();
            generation = now;
        }
        return values.computeIfAbsent(key, factory);
    }

    @Override
    public U apply(T key) {
        return get(key);
    }
}
