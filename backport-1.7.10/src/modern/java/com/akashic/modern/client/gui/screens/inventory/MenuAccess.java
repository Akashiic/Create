package com.akashic.modern.client.gui.screens.inventory;

import net.minecraft.inventory.Container;

public interface MenuAccess<T extends Container> {

    T getMenu();
}
