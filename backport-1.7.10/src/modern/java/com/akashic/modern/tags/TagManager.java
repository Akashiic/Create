package com.akashic.modern.tags;

import java.util.BitSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Conteúdo das tags. Como no 1.7.10 vários blocos e itens modernos dividem o mesmo id, um membro pode ser o objeto
 * inteiro ou só alguns metadatas dele.
 */
public final class TagManager {

    /** Metadatas que fazem parte da tag; {@code null} quer dizer todos. */
    private record Metas(BitSet set) {

        static final Metas ALL = new Metas(null);

        boolean has(int meta) {
            return set == null || meta >= 0 && set.get(meta);
        }
    }

    private static final class Contents {

        final Map<Object, Metas> direct = new LinkedHashMap<>();
        final Set<TagKey<?>> children = new LinkedHashSet<>();
        Map<Object, Metas> flat;
    }

    private static final Map<TagKey<?>, Contents> TAGS = new IdentityHashMap<>();

    private TagManager() {}

    public static synchronized <T> void add(TagKey<T> tag, T value) {
        contents(tag).direct.put(value, Metas.ALL);
        changed();
    }

    public static synchronized <T> void add(TagKey<T> tag, T value, int meta) {
        contents(tag).direct.merge(value, single(meta), TagManager::union);
        changed();
    }

    public static synchronized <T> void addTag(TagKey<T> tag, TagKey<T> child) {
        contents(tag).children.add(child);
        changed();
    }

    public static synchronized <T> void remove(TagKey<T> tag, T value) {
        contents(tag).direct.remove(value);
        changed();
    }

    private static Contents contents(TagKey<?> tag) {
        return TAGS.computeIfAbsent(tag, t -> new Contents());
    }

    private static Metas single(int meta) {
        BitSet bits = new BitSet();
        bits.set(meta);
        return new Metas(bits);
    }

    private static Metas union(Metas a, Metas b) {
        if (a.set == null || b.set == null) return Metas.ALL;
        BitSet bits = (BitSet) a.set.clone();
        bits.or(b.set);
        return new Metas(bits);
    }

    private static void changed() {
        for (Contents c : TAGS.values()) c.flat = null;
    }

    private static Map<Object, Metas> flat(TagKey<?> tag) {
        Contents c = TAGS.get(tag);
        if (c == null) return Map.of();
        Map<Object, Metas> flat = c.flat;
        if (flat != null) return flat;
        synchronized (TagManager.class) {
            Map<Object, Metas> all = new IdentityHashMap<>();
            collect(tag, all, new LinkedHashSet<>());
            return c.flat = all;
        }
    }

    private static void collect(TagKey<?> tag, Map<Object, Metas> into, Set<TagKey<?>> visited) {
        Contents c = TAGS.get(tag);
        if (c == null || !visited.add(tag)) return;
        c.direct.forEach((value, metas) -> into.merge(value, metas, TagManager::union));
        for (TagKey<?> child : c.children) collect(child, into, visited);
    }

    /** Diz se algum metadata do objeto está na tag. */
    public static <T> boolean contains(TagKey<T> tag, T value) {
        return flat(tag).containsKey(value);
    }

    public static <T> boolean contains(TagKey<T> tag, T value, int meta) {
        Metas metas = flat(tag).get(value);
        return metas != null && metas.has(meta);
    }

    @SuppressWarnings("unchecked")
    public static <T> Stream<T> values(TagKey<T> tag) {
        return flat(tag).keySet()
            .stream()
            .map(v -> (T) v);
    }

    @SuppressWarnings("unchecked")
    public static synchronized <T> Stream<TagKey<T>> tagsOf(T value) {
        return TAGS.keySet()
            .stream()
            .filter(t -> flat(t).containsKey(value))
            .map(t -> (TagKey<T>) t)
            .toList()
            .stream();
    }

    @SuppressWarnings("unchecked")
    public static synchronized <T> Stream<TagKey<T>> tagsOf(T value, int meta) {
        return TAGS.keySet()
            .stream()
            .filter(t -> contains((TagKey<T>) t, value, meta))
            .map(t -> (TagKey<T>) t)
            .toList()
            .stream();
    }
}
