package com.akashic.modern.client.renderer.block.model;

/**
 * As trocas de modelo que dependem da pilha. Aqui elas ficam em
 * {@link com.akashic.modern.client.resources.model.BakedModel#resolve}; esta classe só diz "nenhuma" a quem monta um
 * modelo por código.
 */
public final class ItemOverrides {

    public static final ItemOverrides EMPTY = new ItemOverrides();

    private ItemOverrides() {}
}
