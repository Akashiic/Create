package com.akashic.modern.stats;

import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatBasic;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;

/** As estatísticas do jogo moderno que o Create usa, guardadas nas do 1.7.10. */
public final class Stats {

    /** Uma estatística para cada valor de um registro; {@code null} se o 1.7.10 não contar aquele. */
    @FunctionalInterface
    public interface StatType<T> {

        StatBase get(T value);
    }

    public static final StatType<Item> ITEM_USED = byId(StatList.objectUseStats, Item::getIdFromItem);
    public static final StatType<Block> BLOCK_MINED = byId(StatList.mineBlockStatArray, Block::getIdFromBlock);
    public static final StatType<StatBase> CUSTOM = stat -> stat;

    public static final StatBase DEATHS = StatList.deathsStat;
    public static final StatBase BELL_RING = new StatBasic(
        "stat.create.bellRing",
        new ChatComponentTranslation("stat.create.bellRing")).initIndependentStat()
            .registerStat();

    private Stats() {}

    private static <T> StatType<T> byId(StatBase[] stats, Function<T, Integer> id) {
        return value -> {
            int i = id.apply(value);
            return i >= 0 && i < stats.length ? stats[i] : null;
        };
    }
}
