package com.akashic.modern.neoforge.capabilities;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;

/**
 * Quem quer saber quando as capacidades de cada posição mudam. Guarda referências fracas: quem se inscreveu tem de
 * guardar o ouvinte, e quando some sai da lista sozinho.
 */
public final class CapabilityListeners {

    private static final Map<World, CapabilityListeners> BY_WORLD = new WeakHashMap<>();

    private final Map<Long, Map<BlockPos, List<WeakReference<ICapabilityInvalidationListener>>>> byChunk = new HashMap<>();

    private CapabilityListeners() {}

    public static synchronized CapabilityListeners of(World level) {
        return BY_WORLD.computeIfAbsent(level, l -> new CapabilityListeners());
    }

    private static synchronized CapabilityListeners existing(World level) {
        return BY_WORLD.get(level);
    }

    private static long chunk(int x, int z) {
        return x & 0xFFFFFFFFL | (long) z << 32;
    }

    public synchronized void add(BlockPos pos, ICapabilityInvalidationListener listener) {
        pos = pos.immutable();
        List<WeakReference<ICapabilityInvalidationListener>> list = byChunk
            .computeIfAbsent(chunk(pos.getX() >> 4, pos.getZ() >> 4), c -> new HashMap<>())
            .computeIfAbsent(pos, p -> new ArrayList<>());
        // Limpa os que sumiram, senão uma posição consultada para sempre só cresceria.
        list.removeIf(r -> r.get() == null);
        list.add(new WeakReference<>(listener));
    }

    public static void invalidate(World level, BlockPos pos) {
        CapabilityListeners holder = existing(level);
        if (holder == null) return;
        synchronized (holder) {
            var chunk = holder.byChunk.get(chunk(pos.getX() >> 4, pos.getZ() >> 4));
            if (chunk == null) return;
            var list = chunk.get(pos);
            if (list == null) return;
            holder.call(list);
            if (list.isEmpty()) chunk.remove(pos.immutable());
        }
    }

    /** Avisa todas as posições de um chunk que acabou de carregar ou de sair da memória. */
    public static void invalidateChunk(World level, int x, int z) {
        CapabilityListeners holder = existing(level);
        if (holder == null) return;
        synchronized (holder) {
            var chunk = holder.byChunk.get(chunk(x, z));
            if (chunk == null) return;
            for (var list : List.copyOf(chunk.values())) holder.call(list);
            chunk.values()
                .removeIf(List::isEmpty);
            if (chunk.isEmpty()) holder.byChunk.remove(chunk(x, z));
        }
    }

    private void call(List<WeakReference<ICapabilityInvalidationListener>> list) {
        // Um ouvinte pode se inscrever de novo enquanto é avisado.
        for (var reference : List.copyOf(list)) {
            ICapabilityInvalidationListener listener = reference.get();
            if (listener == null || !listener.onInvalidate()) list.remove(reference);
        }
    }
}
