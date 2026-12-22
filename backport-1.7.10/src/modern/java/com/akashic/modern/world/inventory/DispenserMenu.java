package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;

/** Menu de três por três. */
public class DispenserMenu extends GridMenu {

    public DispenserMenu(int id, InventoryPlayer inventory) {
        this(id, inventory, new InventoryBasic("", true, 9));
    }

    public DispenserMenu(int id, InventoryPlayer inventory, IInventory container) {
        super(MenuType.GENERIC_3x3, id, inventory, container, 3, 3, 62, 17, 84);
    }
}
