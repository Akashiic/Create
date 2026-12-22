package com.akashic.modern.world.item.enchantment;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

/** Encantamento pelo nome moderno. Quem faz efeito no jogo é o {@link #legacy() encantamento do 1.7.10}. */
public final class Enchantment {

    public static final Codec<Holder<Enchantment>> CODEC = Codec
        .lazyInitialized(() -> BuiltInRegistries.ENCHANTMENT.holderByNameCodec());
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> STREAM_CODEC = ByteBufCodecs
        .holderRegistry(Registries.ENCHANTMENT);

    private final net.minecraft.enchantment.Enchantment legacy;

    Enchantment(net.minecraft.enchantment.Enchantment legacy) {
        this.legacy = legacy;
    }

    public static Enchantment of(net.minecraft.enchantment.Enchantment legacy) {
        return EnchantmentRegistry.wrap(legacy);
    }

    public net.minecraft.enchantment.Enchantment legacy() {
        return legacy;
    }

    public Component description() {
        return Component.translatable(legacy.getName());
    }

    /** Nome com o nível, como aparece na dica do item. */
    public static Component getFullname(Holder<Enchantment> enchantment, int level) {
        return Component.literal(enchantment.value().legacy.getTranslatedName(level));
    }

    public int getMinLevel() {
        return legacy.getMinLevel();
    }

    public int getMaxLevel() {
        return legacy.getMaxLevel();
    }

    public int getWeight() {
        return legacy.getWeight();
    }

    public int getMinCost(int level) {
        return legacy.getMinEnchantability(level);
    }

    public int getMaxCost(int level) {
        return legacy.getMaxEnchantability(level);
    }

    public boolean canEnchant(ItemStack stack) {
        return EnchantmentRules.canEnchant(this, stack);
    }

    public static boolean areCompatible(Holder<Enchantment> a, Holder<Enchantment> b) {
        return !a.equals(b) && a.value().legacy.canApplyTogether(b.value().legacy)
            && b.value().legacy.canApplyTogether(a.value().legacy);
    }

    @Override
    public String toString() {
        return "Enchantment[" + EnchantmentRegistry.INSTANCE.getKey(this) + "]";
    }
}
