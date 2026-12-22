package com.akashic.modern.ext;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.common.ItemAbility;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;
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

    default SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_EAT;
    }

    default SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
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

    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value()
            .canEnchant(stack);
    }

    default int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.getEnchantments()
            .getLevel(enchantment);
    }

    default ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        return stack.getEnchantments();
    }

    default boolean isEnchantable(ItemStack stack) {
        return ((Item) this).isItemTool(stack);
    }

    default int getEnchantmentValue(ItemStack stack) {
        return ((Item) this).getItemEnchantability(stack);
    }

    default boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return ((Item) this).getIsRepairable(stack, material);
    }

    /** @return {@code null} se não for comida */
    default FoodProperties getFoodProperties(ItemStack stack, EntityLivingBase eater) {
        return stack.get(DataComponents.FOOD);
    }

    /** Se quem segura o item agachado ainda usa o bloco em que clicou. */
    default boolean doesSneakBypassUse(ItemStack stack, World level, BlockPos pos, EntityPlayer player) {
        return ((Item) this).doesSneakBypassUse(level, pos.getX(), pos.getY(), pos.getZ(), player);
    }

    default boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return false;
    }
}
