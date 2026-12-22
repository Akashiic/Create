package com.akashic.modern.neoforge.common.extensions;

import net.minecraft.inventory.Container;

import com.akashic.modern.neoforge.network.IContainerFactory;
import com.akashic.modern.world.inventory.MenuType;

public interface IMenuTypeExtension {

    static <T extends Container> MenuType<T> create(IContainerFactory<T> factory) {
        return new MenuType<>(factory);
    }
}
