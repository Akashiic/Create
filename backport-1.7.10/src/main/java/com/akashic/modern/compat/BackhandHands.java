package com.akashic.modern.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.Hands;

import xonin.backhand.api.core.BackhandUtils;
import xonin.backhand.api.core.EnumHand;
import xonin.backhand.api.core.IBackhandPlayer;

/** A segunda mão do Backhand. Só pode ser carregada com ele instalado. */
public final class BackhandHands implements Hands {

    @Override
    public ItemStack getOffhand(EntityPlayer player) {
        return BackhandUtils.getOffhandItem(player);
    }

    @Override
    public void setOffhand(EntityPlayer player, ItemStack stack) {
        BackhandUtils.setPlayerOffhandItem(player, stack);
    }

    @Override
    public ItemStack getMainHand(EntityPlayer player) {
        return EnumHand.MAIN_HAND.getItem(player);
    }

    @Override
    public void swingOffhand(EntityPlayer player) {
        ((IBackhandPlayer) player).swingOffItem();
    }

    @Override
    public boolean usingOffhand(EntityPlayer player) {
        return BackhandUtils.isUsingOffhand(player);
    }
}
