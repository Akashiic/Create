package com.akashic.modern.world.entity.decoration;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.ModernLivingEntity;
import com.akashic.modern.world.item.ItemStacks;

/** Só o que o Ponder usa: um ponto de vista vivo e parado, que nunca entra em um mundo de verdade. */
public class ArmorStand extends ModernLivingEntity {

    public ArmorStand(World level, double x, double y, double z) {
        super(EntityType.ARMOR_STAND, level);
        setPos(x, y, z);
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStacks.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {}
}
