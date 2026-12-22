package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.phys.BlockHitResult;

/** Item cujo conteúdo pode ser despejado no mundo, por alguém ou por um ejetor. */
public interface DispensibleContainerItem extends ItemLike {

    /** Chamado depois de despejar, para o que mais houver dentro. */
    default void checkExtraContent(EntityPlayer player, World level, ItemStack container, BlockPos pos) {}

    default boolean emptyContents(EntityPlayer player, World level, BlockPos pos, BlockHitResult hit) {
        return emptyContents(player, level, pos, hit, null);
    }

    /**
     * @param player    quem despeja, ou {@code null}
     * @param hit       onde a mira acertou, para tentar o bloco ao lado se este não aceitar; ou {@code null}
     * @param container a pilha despejada, ou {@code null}
     * @return se o conteúdo foi parar em algum lugar
     */
    boolean emptyContents(EntityPlayer player, World level, BlockPos pos, BlockHitResult hit, ItemStack container);
}
