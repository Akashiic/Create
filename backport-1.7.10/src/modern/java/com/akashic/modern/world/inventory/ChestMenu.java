package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;

/** Menu de baú, de uma a seis linhas de nove. */
public class ChestMenu extends GridMenu {

    private final int rows;

    ChestMenu(MenuType<?> type, int id, InventoryPlayer inventory, int rows) {
        this(type, id, inventory, new InventoryBasic("", true, rows * 9), rows);
    }

    public ChestMenu(MenuType<?> type, int id, InventoryPlayer inventory, IInventory container, int rows) {
        super(type, id, inventory, container, 9, rows, 8, 18, 31 + rows * 18);
        this.rows = rows;
    }

    public int getRowCount() {
        return rows;
    }
}
