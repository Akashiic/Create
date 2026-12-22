package com.akashic.modern.world.item.enchantment;

import java.util.Random;
import java.util.function.Consumer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.ItemStacks;

/** Perguntas sobre encantamentos, respondidas pelos do 1.7.10. */
public final class EnchantmentHelper {

    private EnchantmentHelper() {}

    private static DataComponentType<ItemEnchantments> storage(ItemStack stack) {
        return stack.getItem() == Items.enchanted_book ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }

    /** Encantamentos que a bigorna usaria: os guardados, se for um livro, ou os do próprio item. */
    public static ItemEnchantments getEnchantmentsForCrafting(ItemStack stack) {
        return stack.getOrDefault(storage(stack), ItemEnchantments.EMPTY);
    }

    public static void setEnchantments(ItemStack stack, ItemEnchantments enchantments) {
        stack.set(storage(stack), enchantments);
    }

    public static ItemEnchantments updateEnchantments(ItemStack stack, Consumer<ItemEnchantments.Mutable> change) {
        ItemEnchantments.Mutable levels = new ItemEnchantments.Mutable(getEnchantmentsForCrafting(stack));
        change.accept(levels);
        ItemEnchantments result = levels.toImmutable();
        setEnchantments(stack, result);
        return result;
    }

    public static boolean hasAnyEnchantments(ItemStack stack) {
        return !stack.isEmpty() && (!stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .isEmpty()
            || !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                .isEmpty());
    }

    public static int getItemEnchantmentLevel(Holder<Enchantment> enchantment, ItemStack stack) {
        return stack.getEnchantmentLevel(enchantment);
    }

    private static int level(ResourceKey<Enchantment> key, ItemStack stack) {
        Enchantment found = BuiltInRegistries.ENCHANTMENT.get(key);
        return found == null ? 0 : stack.getEnchantmentLevel(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(found));
    }

    /** Custo, em níveis, de uma das três ofertas da mesa de encantamento. */
    public static int getEnchantmentCost(Random random, int slot, int power, ItemStack stack) {
        return net.minecraft.enchantment.EnchantmentHelper
            .calcItemStackEnchantability(random, slot, power, ItemStacks.unwrap(stack));
    }

    /** Cada nível de Repulsão soma um à força do empurrão. */
    public static float modifyKnockback(WorldServer level, ItemStack stack, Entity target, DamageSource source,
        float knockback) {
        return knockback + level(Enchantments.KNOCKBACK, stack);
    }

    /** Efeitos que os encantamentos dos dois lados têm depois de um golpe: espinhos e ruína dos artrópodes. */
    public static void doPostAttackEffects(WorldServer level, Entity victim, DamageSource source) {
        if (!(source.getEntity() instanceof EntityLivingBase attacker)) return;
        if (victim instanceof EntityLivingBase living)
            net.minecraft.enchantment.EnchantmentHelper.func_151384_a(living, attacker);
        net.minecraft.enchantment.EnchantmentHelper.func_151385_b(attacker, victim);
    }
}
