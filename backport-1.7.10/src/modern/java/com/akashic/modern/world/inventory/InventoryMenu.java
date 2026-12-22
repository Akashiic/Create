package com.akashic.modern.world.inventory;

import net.minecraft.util.ResourceLocation;

/** O menu do inventário do jogador é o do 1.7.10; daqui o código do port só usa o nome do atlas de blocos. */
public final class InventoryMenu {

    /** Escrito por extenso porque o servidor não tem a classe {@code TextureMap}. */
    public static final ResourceLocation BLOCK_ATLAS = new ResourceLocation("textures/atlas/blocks.png");

    private InventoryMenu() {}
}
