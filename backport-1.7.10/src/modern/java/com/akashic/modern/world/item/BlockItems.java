package com.akashic.modern.world.item;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** Qual é o item de cada bloco do port. Um bloco pode ter vários itens que o colocam, e só um deles é o dele. */
public final class BlockItems {

    private static final Map<Block, Item> BY_BLOCK = new IdentityHashMap<>();

    private BlockItems() {}

    /** Item que coloca um bloco. */
    public interface Placer {

        Block getBlock();

        /** Diz de quais blocos este item é o principal. */
        void registerBlocks(Map<Block, Item> items, Item self);
    }

    /** @return {@code null} se o bloco não tem item */
    public static Item get(Block block) {
        Item item = BY_BLOCK.get(block);
        return item != null ? item : Item.getItemFromBlock(block);
    }

    /**
     * Chame logo antes de registrar o item. O FML dá ao item de um bloco o número do próprio bloco, e dois itens não
     * podem ter o mesmo. Os que não são o principal ficam com o número de um bloco vazio, que nunca vai para o mundo.
     */
    public static void claim(Item item, String name) {
        if (!(item instanceof Placer placer)) return;
        placer.registerBlocks(BY_BLOCK, item);
        if (BY_BLOCK.get(placer.getBlock()) == item) return;
        Block empty = new Empty();
        GameRegistry.registerBlock(empty, null, name);
        ReflectionHelper.setPrivateValue(ItemBlock.class, (ItemBlock) item, empty, "field_150939_a");
    }

    private static final class Empty extends Block {

        Empty() {
            super(Material.air);
            setBlockName("air");
        }
    }
}
