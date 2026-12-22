package com.akashic.modern.ext;

import net.minecraft.inventory.Slot;

/** Acesso ao que é privado no {@code GuiContainer} do 1.7.10. */
public interface ContainerScreenExt {

    /** O espaço sob o mouse no último desenho. Implementado no mixin. */
    default Slot modern$getHoveredSlot() {
        throw new AssertionError();
    }
}
