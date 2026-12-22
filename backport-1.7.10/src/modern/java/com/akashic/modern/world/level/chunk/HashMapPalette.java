package com.akashic.modern.world.level.chunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.akashic.modern.core.IdMap;

/** Numera valores na ordem em que aparecem, para gravar cada um deles uma vez só. */
public class HashMapPalette<T> {

    /** Chamado quando o número de um valor não cabe mais na quantidade de bits combinada. */
    @FunctionalInterface
    public interface PaletteResize<T> {

        /** @return o número que o valor recebeu */
        int onResize(int bits, T value);
    }

    /** Os valores e os números deles. O mesmo valor pode ser acrescentado de novo, e então fica com o primeiro número. */
    public static final class Values<T> implements IdMap<T> {

        private final List<T> byId = new ArrayList<>();
        private final Map<T, Integer> ids = new HashMap<>();

        public int add(T value) {
            int id = byId.size();
            byId.add(value);
            ids.putIfAbsent(value, id);
            return id;
        }

        public void clear() {
            byId.clear();
            ids.clear();
        }

        @Override
        public int getId(T value) {
            return ids.getOrDefault(value, DEFAULT);
        }

        @Override
        public T byId(int id) {
            return id >= 0 && id < byId.size() ? byId.get(id) : null;
        }

        @Override
        public int size() {
            return byId.size();
        }

        @Override
        public Iterator<T> iterator() {
            return byId.iterator();
        }
    }

    public final Values<T> values = new Values<>();

    private final int bits;
    private final PaletteResize<T> resizeHandler;

    /** @param registry só serviria para mandar a paleta pela rede, o que o Create não faz */
    public HashMapPalette(IdMap<T> registry, int bits, PaletteResize<T> resizeHandler) {
        this.bits = bits;
        this.resizeHandler = resizeHandler;
    }

    public int idFor(T value) {
        int id = values.getId(value);
        if (id != IdMap.DEFAULT) return id;
        id = values.add(value);
        return id < 1 << bits ? id : resizeHandler.onResize(bits + 1, value);
    }

    public T valueFor(int id) {
        T value = values.byId(id);
        if (value == null) throw new IllegalStateException("Número fora da paleta: " + id);
        return value;
    }

    public int getSize() {
        return values.size();
    }
}
