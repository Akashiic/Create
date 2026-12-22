package com.akashic.modern.world;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.item.ItemStacks;

/** Espalha o conteúdo de um inventário pelo chão. */
public final class Containers {

    private static final Random RANDOM = new Random();

    private Containers() {}

    public static void dropContents(World level, BlockPos pos, IInventory inventory) {
        for (int i = 0; i < inventory.getSizeInventory(); i++) dropItemStack(
            level,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            ItemStacks.wrap(inventory.getStackInSlot(i)));
    }

    public static void dropContents(World level, BlockPos pos, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
    }

    public static void dropItemStack(World level, double x, double y, double z, ItemStack stack) {
        double size = 0.25, room = 1 - size, half = size / 2;
        double px = Math.floor(x) + RANDOM.nextDouble() * room + half;
        double py = Math.floor(y) + RANDOM.nextDouble() * room;
        double pz = Math.floor(z) + RANDOM.nextDouble() * room + half;
        while (!stack.isEmpty()) {
            EntityItem entity = new EntityItem(level, px, py, pz, stack.split(RANDOM.nextInt(21) + 10));
            float spread = 0.05F;
            entity.motionX = triangle(0, 2.2972 * spread);
            entity.motionY = triangle(0.2, 2.2972 * spread);
            entity.motionZ = triangle(0, 2.2972 * spread);
            level.spawnEntityInWorld(entity);
        }
    }

    private static double triangle(double middle, double spread) {
        return middle + spread * (RANDOM.nextDouble() - RANDOM.nextDouble());
    }
}
