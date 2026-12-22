package com.akashic.modern.world.item;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.IFuelHandler;
import cpw.mods.fml.common.registry.GameRegistry;

/** Tempo de queima dos itens do port na fornalha. */
public final class BurnTimes implements IFuelHandler {

    private static final Map<Item, Integer> TICKS = new IdentityHashMap<>();

    private BurnTimes() {}

    public static synchronized void set(Item item, int ticks) {
        if (TICKS.isEmpty()) GameRegistry.registerFuelHandler(new BurnTimes());
        TICKS.put(item, ticks);
    }

    @Override
    public int getBurnTime(ItemStack fuel) {
        return TICKS.getOrDefault(fuel.getItem(), 0);
    }
}
