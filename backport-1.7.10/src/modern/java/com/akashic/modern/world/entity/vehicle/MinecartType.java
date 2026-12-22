package com.akashic.modern.world.entity.vehicle;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Os tipos de carrinho. O 1.7.10 os guarda como números, na mesma ordem usada aqui. */
public enum MinecartType {

    RIDEABLE,
    CHEST,
    FURNACE,
    TNT,
    SPAWNER,
    HOPPER,
    COMMAND_BLOCK;

    /** Carrinhos de outros mods podem ter números próprios; para esses a resposta é nula. */
    public static MinecartType of(EntityMinecart cart) {
        int type = cart.getMinecartType();
        return type >= 0 && type < values().length ? values()[type] : null;
    }

    /** Cria o carrinho com o nome dado ao item. */
    public static EntityMinecart create(World level, double x, double y, double z, MinecartType type, ItemStack stack) {
        EntityMinecart cart = EntityMinecart.createMinecart(level, x, y, z, type.ordinal());
        if (stack.hasDisplayName()) cart.setMinecartName(stack.getDisplayName());
        return cart;
    }
}
