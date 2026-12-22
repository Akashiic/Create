package com.akashic.modern.neoforge.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import com.akashic.modern.client.renderer.RenderType;

/** Conjunto imutável de camadas de bloco, percorrido na ordem em que o jogo as desenha. */
public final class ChunkRenderTypeSet implements Iterable<RenderType> {

    private static final List<RenderType> ORDER = RenderType.chunkBufferLayers();
    private static final ChunkRenderTypeSet[] SETS = new ChunkRenderTypeSet[1 << ORDER.size()];

    static {
        for (int i = 0; i < SETS.length; i++) SETS[i] = new ChunkRenderTypeSet(i);
    }

    private final int bits;
    private final List<RenderType> types;

    private ChunkRenderTypeSet(int bits) {
        this.bits = bits;
        List<RenderType> list = new ArrayList<>();
        for (int i = 0; i < ORDER.size(); i++) if ((bits >> i & 1) != 0) list.add(ORDER.get(i));
        types = List.copyOf(list);
    }

    public static ChunkRenderTypeSet none() {
        return SETS[0];
    }

    public static ChunkRenderTypeSet all() {
        return SETS[SETS.length - 1];
    }

    public static ChunkRenderTypeSet of(RenderType... types) {
        return of(List.of(types));
    }

    public static ChunkRenderTypeSet of(Collection<RenderType> types) {
        int bits = 0;
        for (RenderType type : types) {
            int i = ORDER.indexOf(type);
            if (i < 0) throw new IllegalArgumentException("Não é uma camada de blocos: " + type);
            bits |= 1 << i;
        }
        return SETS[bits];
    }

    public static ChunkRenderTypeSet union(ChunkRenderTypeSet... sets) {
        return union(List.of(sets));
    }

    public static ChunkRenderTypeSet union(Iterable<ChunkRenderTypeSet> sets) {
        int bits = 0;
        for (ChunkRenderTypeSet set : sets) bits |= set.bits;
        return SETS[bits];
    }

    public boolean isEmpty() {
        return bits == 0;
    }

    public boolean contains(RenderType type) {
        return types.contains(type);
    }

    @Override
    public Iterator<RenderType> iterator() {
        return types.iterator();
    }

    public List<RenderType> asList() {
        return types;
    }
}
