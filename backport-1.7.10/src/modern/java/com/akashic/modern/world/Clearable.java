package com.akashic.modern.world;

public interface Clearable {

    void clearContent();

    static void tryClear(Object object) {
        if (object instanceof Clearable c) c.clearContent();
        else if (object instanceof net.minecraft.inventory.IInventory inv)
            for (int i = 0; i < inv.getSizeInventory(); i++) inv.setInventorySlotContents(i, null);
    }
}
