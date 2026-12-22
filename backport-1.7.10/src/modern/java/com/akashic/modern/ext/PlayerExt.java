package com.akashic.modern.ext;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.item.ItemStacks;

/** Métodos do jogo moderno acrescentados a {@link EntityPlayer}. Pilhas vazias são {@link ItemStacks#EMPTY}. */
public interface PlayerExt {

    private EntityPlayer player() {
        return (EntityPlayer) this;
    }

    default ItemStack getItemInHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? getMainHandItem() : getOffhandItem();
    }

    default ItemStack getMainHandItem() {
        return ItemStacks.wrap(player().getCurrentEquippedItem());
    }

    default ItemStack getOffhandItem() {
        return ItemStacks.wrap(Hands.get().getOffhand(player()));
    }

    default void setItemInHand(InteractionHand hand, ItemStack stack) {
        ItemStack raw = ItemStacks.unwrap(stack);
        if (hand == InteractionHand.MAIN_HAND) player().setCurrentItemOrArmor(0, raw);
        else Hands.get().setOffhand(player(), raw);
    }

    default boolean isCreative() {
        return player().capabilities.isCreativeMode;
    }

    default boolean mayBuild() {
        return player().capabilities.allowEdit;
    }

    default boolean canInteractWithBlock(BlockPos pos, double extra) {
        double reach = (isCreative() ? 5 : 4.5) + extra;
        double x = Math.max(Math.max(pos.getX() - player().posX, player().posX - pos.getX() - 1), 0);
        double eye = player().boundingBox.minY + player().getEyeHeight();
        double y = Math.max(Math.max(pos.getY() - eye, eye - pos.getY() - 1), 0);
        double z = Math.max(Math.max(pos.getZ() - player().posZ, player().posZ - pos.getZ() - 1), 0);
        return x * x + y * y + z * z < reach * reach;
    }
}
