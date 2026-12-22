package com.akashic.modern.world.item;

import net.minecraft.world.World;

/** De onde a dica de um item tira o que precisa. É o {@code Item.TooltipContext} do jogo moderno. */
public interface ItemTooltipContext {

    /** @return o mundo, ou {@code null} se não há um aberto */
    World level();
}
