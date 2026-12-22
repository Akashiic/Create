package com.akashic.modern.neoforge.capabilities;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.IFluidContainerItem;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandlerItem;
import com.akashic.modern.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.wrapper.InvWrapper;
import com.akashic.modern.neoforge.items.wrapper.SidedInvWrapper;
import com.akashic.modern.world.item.BucketItem;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Faz os inventários, tanques e recipientes do 1.7.10, do jogo e dos outros mods, aparecerem como capacidades. O jogo
 * moderno faz o mesmo com os blocos dele, um por um.
 */
final class LegacyCapabilities {

    private LegacyCapabilities() {}

    static void register() {
        Capabilities.ItemHandler.BLOCK.registerFallback(LegacyCapabilities::items);
        Capabilities.FluidHandler.BLOCK.registerFallback(LegacyCapabilities::fluids);
        Capabilities.ItemHandler.ENTITY.registerFallback((entity, context) -> items(entity));
        Capabilities.ItemHandler.ENTITY_AUTOMATION.registerFallback((entity, side) -> items(entity));
        Capabilities.FluidHandler.ENTITY.registerFallback(LegacyCapabilities::fluids);
        Capabilities.FluidHandler.ITEM.registerFallback((stack, context) -> fluidItem(stack));
    }

    private static IItemHandler items(World level, BlockPos pos, BlockState state, TileEntity be, Direction side) {
        // As entidades do port dizem elas mesmas o que oferecem.
        if (be instanceof ModernBlockEntity || !(be instanceof IInventory inventory)) return null;
        if (be instanceof TileEntityChest) inventory = wholeChest(level, pos, state.getBlock(), inventory);
        // Sem lado, quem pergunta quer o inventário inteiro.
        return side != null && inventory instanceof ISidedInventory sided ? new SidedInvWrapper(sided, side)
            : new InvWrapper(inventory);
    }

    /** Junta as duas metades de um baú duplo, na mesma ordem em que a tela dele as mostra. */
    private static IInventory wholeChest(World level, BlockPos pos, Block block, IInventory chest) {
        for (Direction d : new Direction[] { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH }) {
            BlockPos other = pos.relative(d);
            if (!level.isLoaded(other) || level.getBlock(other.getX(), other.getY(), other.getZ()) != block
                || !(level.getBlockEntity(other) instanceof TileEntityChest half)) continue;
            boolean otherFirst = d == Direction.WEST || d == Direction.NORTH;
            return new InventoryLargeChest(
                "container.chestDouble",
                otherFirst ? half : chest,
                otherFirst ? chest : half);
        }
        return chest;
    }

    private static IFluidHandler fluids(World level, BlockPos pos, BlockState state, TileEntity be, Direction side) {
        return be instanceof ModernBlockEntity || !(be instanceof net.minecraftforge.fluids.IFluidHandler tank) ? null
            : new LegacyFluidHandler(tank, forge(side));
    }

    private static IItemHandler items(Entity entity) {
        return entity instanceof IInventory inventory ? new InvWrapper(inventory) : null;
    }

    private static IFluidHandler fluids(Entity entity, Direction side) {
        return entity instanceof net.minecraftforge.fluids.IFluidHandler tank
            ? new LegacyFluidHandler(tank, forge(side))
            : null;
    }

    private static ForgeDirection forge(Direction side) {
        return side == null ? ForgeDirection.UNKNOWN : ForgeDirection.getOrientation(side.get3DDataValue());
    }

    private static IFluidHandlerItem fluidItem(ItemStack stack) {
        if (stack.getItem() instanceof IFluidContainerItem) return new LegacyFluidItem.Tank(stack);
        // No jogo moderno garrafas e poções não têm esta capacidade; o Create trata delas à parte.
        if (stack.getItem() == Items.glass_bottle || stack.getItem() == Items.potionitem) return null;
        if (BucketItem.isPlain(stack.getItem()) || stack.getItem() == Items.milk_bucket) return new FluidBucketWrapper(stack);
        return FluidContainerRegistry.isContainer(stack) ? new LegacyFluidItem.Swapped(stack) : null;
    }
}
