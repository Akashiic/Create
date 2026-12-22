package com.akashic.modern.world.level.block.entity;

import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.ext.BlockEntityExt;

/** A caixa de shulker do Et Futurum. Estende {@link BlockEntityExt} para o seu {@code collectComponents} valer. */
public interface ShulkerBoxBlockEntity extends BlockEntityExt, IInventory {

    /** Já existe no Et Futurum: grava o conteúdo, a cor e o nome na pilha. */
    ItemStack writeToStack(ItemStack stack);

    default boolean isEmpty() {
        for (int slot = 0; slot < getSizeInventory(); slot++) {
            ItemStack stack = getStackInSlot(slot);
            if (stack != null && !stack.isEmpty()) return false;
        }
        return true;
    }

    /** O que a caixa quebrada levaria com ela. */
    @Override
    default DataComponentMap collectComponents() {
        ItemStack stack = writeToStack(new ItemStack(((TileEntity) this).getBlockType()));
        DataComponentMap.Builder found = DataComponentMap.builder();
        for (DataComponentType<?> type : List
            .of(DataComponents.CONTAINER, DataComponents.CUSTOM_NAME, DataComponents.CUSTOM_DATA)) copy(stack, type, found);
        return found.build();
    }

    private static <T> void copy(ItemStack stack, DataComponentType<T> type, DataComponentMap.Builder to) {
        T value = stack.get(type);
        if (value != null) to.set(type, value);
    }
}
