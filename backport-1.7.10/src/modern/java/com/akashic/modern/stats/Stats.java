package com.akashic.modern.stats;

import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatBasic;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;

/** As estatísticas do 1.7.10 com os nomes do jogo moderno. Podem ser {@code null}: nem todo bloco e item tem uma. */
public final class Stats {

    public static final StatType<Block> BLOCK_MINED = new StatType<>(b -> of(StatList.mineBlockStatArray, Block.getIdFromBlock(b)));
    public static final StatType<Item> ITEM_USED = new StatType<>(i -> of(StatList.objectUseStats, Item.getIdFromItem(i)));
    /** As que contam uma coisa só, e não uma por bloco ou item. */
    public static final StatType<StatBase> CUSTOM = new StatType<>(stat -> stat);

    public static final StatBase DEATHS = StatList.deathsStat;
    public static final StatBase BELL_RING = new StatBasic(
        "stat.bellRing",
        new ChatComponentTranslation("stat.bellRing")).registerStat();

    private Stats() {}

    private static StatBase of(StatBase[] stats, int id) {
        return id >= 0 && id < stats.length ? stats[id] : null;
    }

    public static final class StatType<T> {

        private final Function<T, StatBase> find;

        private StatType(Function<T, StatBase> find) {
            this.find = find;
        }

        public StatBase get(T object) {
            return find.apply(object);
        }
    }
}
