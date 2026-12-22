package com.akashic.modern.world.item;

import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

/** Consultas sobre o mapa do jogo. */
public final class MapItem {

    private MapItem() {}

    /** @return {@code null} se o item não é um mapa preenchido */
    public static MapData getSavedData(ItemStack stack, World level) {
        return stack.getItem() instanceof ItemMap map ? map.getMapData(stack, level) : null;
    }
}
