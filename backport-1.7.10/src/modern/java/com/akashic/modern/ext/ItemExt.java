package com.akashic.modern.ext;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.ItemLike;

/** Métodos do jogo moderno acrescentados a {@link Item}. */
public interface ItemExt extends ItemLike {

    @Override
    default Item asItem() {
        return (Item) this;
    }

    default ItemStack getDefaultInstance() {
        return ItemStacks.of(this);
    }

    default Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    default String getDescriptionId() {
        return ((Item) this).getUnlocalizedName() + ".name";
    }

    default Component getName(ItemStack stack) {
        return Component.literal(((Item) this).getItemStackDisplayName(stack));
    }

    default Holder<Item> builtInRegistryHolder() {
        return BuiltInRegistries.ITEM.wrapAsHolder((Item) this);
    }

    default boolean canFitInsideContainerItems() {
        return true;
    }

    default int getDefaultMaxStackSize() {
        return ((Item) this).getItemStackLimit();
    }

    default ItemStack getCraftingRemainingItem(ItemStack stack) {
        return ItemStacks.wrap(((Item) this).getContainerItem(stack));
    }

    default boolean hasCraftingRemainingItem(ItemStack stack) {
        return ((Item) this).hasContainerItem(stack);
    }
}
