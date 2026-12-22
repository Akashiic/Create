package com.akashic.modern.tags;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Flattening.FlatBlock;
import com.akashic.modern.core.Flattening.FlatItem;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Conteúdo das tags. Como no 1.7.10 vários blocos e itens modernos dividem o mesmo id, um membro pode ser o objeto
 * inteiro ou só alguns metadatas dele.
 */
public final class TagManager {

    /** Metadatas que fazem parte da tag; {@code null} quer dizer todos. */
    private record Metas(BitSet set) {

        static final Metas ALL = new Metas(null);

        static Metas range(int lo, int hi) {
            BitSet bits = new BitSet();
            bits.set(lo, hi + 1);
            return new Metas(bits);
        }

        boolean has(int meta) {
            return set == null || meta >= 0 && set.get(meta);
        }

        Metas with(Metas other) {
            if (set == null || other.set == null) return ALL;
            BitSet bits = (BitSet) set.clone();
            bits.or(other.set);
            return new Metas(bits);
        }

        /** @return {@code null} se não sobra nada */
        Metas without(Metas other) {
            if (set == null || other.set == null) return other.set == null ? null : this;
            BitSet bits = (BitSet) set.clone();
            bits.andNot(other.set);
            return bits.isEmpty() ? null : new Metas(bits);
        }
    }

    /** Recebe membros de uma tag. */
    public interface Members<T> {

        /** O objeto com qualquer metadata. */
        void add(T value);

        /** Só os metadatas de {@code lo} a {@code hi}, inclusive. */
        void add(T value, int lo, int hi);
    }

    /** Membros que ficam em outro lugar, como o dicionário de minérios, e podem mudar com o jogo aberto. */
    public interface Source<T> {

        void collect(Members<T> members);
    }

    private static final class Contents {

        final Map<Object, Metas> direct = new LinkedHashMap<>();
        final Set<TagKey<?>> children = new LinkedHashSet<>();
        final List<Source<?>> sources = new ArrayList<>();
        final Map<Object, Metas> removed = new LinkedHashMap<>();
        volatile Flat flat;
    }

    /** Tudo o que está na tag, já somando as que ela contém, na versão em que foi calculado. */
    private record Flat(int version, Map<Object, Metas> members) {}

    private static final class Collector<T> implements Members<T> {

        final Map<Object, Metas> found;

        Collector(Map<Object, Metas> found) {
            this.found = found;
        }

        @Override
        public void add(T value) {
            merge(value, Metas.ALL);
        }

        @Override
        public void add(T value, int lo, int hi) {
            merge(value, Metas.range(lo, hi));
        }

        void merge(Object value, Metas metas) {
            found.merge(value, metas, Metas::with);
        }
    }

    private static final Map<TagKey<?>, Contents> TAGS = new ConcurrentHashMap<>();
    private static volatile int version;

    private TagManager() {}

    public static <T> void add(TagKey<T> tag, T value) {
        edit(tag).add(value);
    }

    public static <T> void add(TagKey<T> tag, T value, int meta) {
        edit(tag).add(value, meta, meta);
    }

    /** Para acrescentar vários membros. */
    public static <T> Members<T> edit(TagKey<T> tag) {
        Contents c = contents(tag);
        Collector<T> direct = new Collector<>(c.direct);
        return new Members<>() {

            @Override
            @SuppressWarnings("unchecked")
            public void add(T value) {
                synchronized (TagManager.class) {
                    if (value instanceof FlatItem flat) Flattening.items(flat.name, (Members<Item>) (Members<?>) this);
                    else if (value instanceof FlatBlock flat) Flattening.blocks(flat.name, (Members<Block>) (Members<?>) this);
                    else direct.add(value);
                    invalidate();
                }
            }

            @Override
            public void add(T value, int lo, int hi) {
                synchronized (TagManager.class) {
                    direct.add(value, lo, hi);
                    invalidate();
                }
            }
        };
    }

    public static synchronized <T> void addTag(TagKey<T> tag, TagKey<T> child) {
        contents(tag).children.add(child);
        invalidate();
    }

    public static synchronized <T> void addSource(TagKey<T> tag, Source<T> source) {
        contents(tag).sources.add(source);
        invalidate();
    }

    /** Tira o objeto da tag, mesmo que ele venha de outra que ela contém. */
    public static synchronized <T> void remove(TagKey<T> tag, T value) {
        Contents c = contents(tag);
        c.direct.remove(value);
        c.removed.put(value, Metas.ALL);
        invalidate();
    }

    /** Esvazia a tag, para quem quer trocar todo o conteúdo dela. */
    static synchronized void clear(TagKey<?> tag) {
        TAGS.put(tag, new Contents());
        invalidate();
    }

    private static Contents contents(TagKey<?> tag) {
        Contents c = TAGS.get(tag);
        if (c != null) return c;
        Contents created = new Contents();
        created.sources.addAll(OreTags.sources(tag));
        Contents before = TAGS.putIfAbsent(tag, created);
        return before != null ? before : created;
    }

    /** Muda sempre que o conteúdo de alguma tag muda. Serve para saber se um resultado guardado ainda vale. */
    public static int version() {
        return version;
    }

    /** Avisa que algo de onde as tags leem mudou. */
    public static synchronized void invalidate() {
        version++;
    }

    private static Map<Object, Metas> flat(TagKey<?> tag) {
        Contents c = contents(tag);
        Flat flat = c.flat;
        if (flat != null && flat.version == version) return flat.members;
        synchronized (TagManager.class) {
            int now = version;
            Map<Object, Metas> members = build(tag, new LinkedHashSet<>());
            c.flat = new Flat(now, members);
            return members;
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Map<Object, Metas> build(TagKey<?> tag, Set<TagKey<?>> path) {
        Map<Object, Metas> all = new LinkedHashMap<>();
        if (!path.add(tag)) return all;
        Contents c = contents(tag);
        Collector<?> into = new Collector<>(all);
        c.direct.forEach(into::merge);
        for (TagKey<?> child : c.children) build(child, path).forEach(into::merge);
        for (Source<?> source : c.sources) source.collect((Members) into);
        c.removed.forEach((value, metas) -> all.computeIfPresent(value, (v, m) -> m.without(metas)));
        path.remove(tag);
        return all;
    }

    /** Diz se algum metadata do objeto está na tag. */
    public static <T> boolean contains(TagKey<T> tag, T value) {
        if (value instanceof FlatItem flat) {
            ItemStack real = flat.real(1);
            return !real.isEmpty() && contains(tag, real.getItem(), real.getItemDamage());
        }
        if (value instanceof FlatBlock flat) {
            BlockState real = flat.real();
            return !real.isAir() && contains(tag, real.getBlock(), real.getMeta());
        }
        return flat(tag).containsKey(value);
    }

    public static boolean contains(TagKey<?> tag, Object value, int meta) {
        Metas metas = flat(tag).get(value);
        return metas != null && metas.has(meta);
    }

    /** Todas as tags já citadas por alguém, com conteúdo ou não. */
    public static Set<TagKey<?>> known() {
        return Set.copyOf(TAGS.keySet());
    }

    public static boolean isEmpty(TagKey<?> tag) {
        return flat(tag).isEmpty();
    }

    @SuppressWarnings("unchecked")
    public static <T> Stream<T> values(TagKey<T> tag) {
        return flat(tag).keySet()
            .stream()
            .map(v -> (T) v);
    }

    /** Tags do mesmo registro que já foram citadas por alguém e que têm o objeto. */
    @SuppressWarnings("unchecked")
    public static <T> Stream<TagKey<T>> tagsOf(T value) {
        return TAGS.keySet()
            .stream()
            .filter(t -> contains((TagKey<T>) t, value))
            .map(t -> (TagKey<T>) t)
            .sorted((a, b) -> a.location()
                .toString()
                .compareTo(
                    b.location()
                        .toString()));
    }

    @SuppressWarnings("unchecked")
    public static <T> Stream<TagKey<T>> tagsOf(T value, int meta) {
        return TAGS.keySet()
            .stream()
            .filter(t -> contains(t, value, meta))
            .map(t -> (TagKey<T>) t)
            .sorted((a, b) -> a.location()
                .toString()
                .compareTo(
                    b.location()
                        .toString()));
    }

    /** Um item de cada tipo que está na tag, na ordem em que entraram. */
    public static List<ItemStack> stacks(TagKey<Item> tag) {
        List<ItemStack> found = new ArrayList<>();
        flat(tag).forEach((value, metas) -> {
            Item item = (Item) value;
            for (int meta : metas(item, metas)) found.add(new ItemStack(item, 1, meta));
        });
        return found;
    }

    /** Como {@link #stacks}, com os itens dos blocos de uma tag de blocos. */
    public static List<ItemStack> blockStacks(TagKey<Block> tag) {
        List<ItemStack> found = new ArrayList<>();
        flat(tag).forEach((value, metas) -> {
            Block block = (Block) value;
            Item item = Item.getItemFromBlock(block);
            if (item == null) return;
            // O metadata do bloco pode dizer também para que lado ele está virado; o do item, não.
            Set<Integer> kinds = new TreeSet<>();
            if (metas.set == null) kinds.addAll(metas(item, metas));
            else metas.set.stream()
                .forEach(meta -> kinds.add(Flattening.kindOf(block, meta)));
            for (int meta : kinds) found.add(new ItemStack(item, 1, meta));
        });
        return found;
    }

    private static Collection<Integer> metas(Item item, Metas metas) {
        if (metas.set != null) {
            // Uma faixa inteira, como a das poções de arremesso, é mostrada pelo primeiro.
            int first = metas.set.nextSetBit(0);
            return metas.set.cardinality() > 256 ? List.of(first)
                : metas.set.stream()
                    .boxed()
                    .toList();
        }
        Set<Integer> known = item.getHasSubtypes() ? Flattening.knownMetas(item) : Set.of();
        return known.isEmpty() ? List.of(0) : known;
    }
}
