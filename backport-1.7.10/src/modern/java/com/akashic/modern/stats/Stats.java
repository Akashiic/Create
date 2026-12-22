package com.akashic.modern.stats;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;

/** Estatísticas do jogo moderno. As que o 1.7.10 não conta são {@code null}, e dar uma delas não faz nada. */
public final class Stats {

    /** Uma estatística para cada coisa de um tipo. */
    @FunctionalInterface
    public interface StatType<T> {

        StatBase get(T of);
    }

    public static final StatType<Block> BLOCK_MINED = b -> at(StatList.mineBlockStatArray, Block.getIdFromBlock(b));
    public static final StatType<Item> ITEM_USED = i -> at(StatList.objectUseStats, Item.getIdFromItem(i));
    public static final StatType<StatBase> CUSTOM = stat -> stat;
    public static final StatBase DEATHS = StatList.deathsStat;
    public static final StatBase BELL_RING = null;

    private Stats() {}

    private static StatBase at(StatBase[] all, int id) {
        return id < 0 || id >= all.length ? null : all[id];
    }
}
