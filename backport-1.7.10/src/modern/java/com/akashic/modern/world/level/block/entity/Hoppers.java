package com.akashic.modern.world.level.block.entity;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.ItemStacks;

/** As contas do funil que outros blocos também usam. */
public final class Hoppers {

    private Hoppers() {}

    /** Inventário em {@code pos}, seja de um bloco ou de uma entidade, ou {@code null}. */
    public static IInventory getContainerAt(World level, BlockPos pos) {
        return TileEntityHopper.func_145893_b(level, pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Põe a pilha onde couber.
     *
     * @param from quem está entregando; o 1.7.10 não usa
     * @param side lado do inventário por onde ela entra, ou {@code null}
     * @return o que não coube
     */
    public static ItemStack addItem(IInventory from, IInventory to, ItemStack stack, Direction side) {
        ItemStack rest = TileEntityHopper.func_145889_a(to, stack, side == null ? -1 : side.get3DDataValue());
        return rest == null ? ItemStacks.EMPTY : rest;
    }
}
