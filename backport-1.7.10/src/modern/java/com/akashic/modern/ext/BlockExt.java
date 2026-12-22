package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.block.state.BlockState;

/** Métodos do jogo moderno acrescentados a {@link Block}. */
public interface BlockExt extends ItemLike {

    default BlockState defaultBlockState() {
        return BlockState.of((Block) this);
    }

    @Override
    default Item asItem() {
        return Item.getItemFromBlock((Block) this);
    }

    default String getDescriptionId() {
        return ((Block) this).getUnlocalizedName() + ".name";
    }
}
