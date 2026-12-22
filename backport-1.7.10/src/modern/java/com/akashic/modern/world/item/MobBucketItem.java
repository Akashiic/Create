package com.akashic.modern.world.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;

/** Balde com um bicho dentro. O 1.7.10 não tem nenhum; serve para outro mod que queira ter. */
public abstract class MobBucketItem extends ItemBucket {

    protected MobBucketItem(Block fluid) {
        super(fluid);
    }

    /** Solta o bicho onde a água foi posta. */
    public abstract void checkExtraContent(EntityPlayer player, World level, ItemStack stack, BlockPos pos);
}
