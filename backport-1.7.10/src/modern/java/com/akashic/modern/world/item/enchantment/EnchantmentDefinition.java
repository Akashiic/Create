package com.akashic.modern.world.item.enchantment;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.HolderSet;
import com.akashic.modern.core.RegistryCodecs;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.util.ExtraCodecs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Encantamento descrito por um arquivo de dados. O efeito dos do Create está no código dele, que só pergunta o nível.
 *
 * @param supported onde ele pode ser posto
 * @param anvilCost não é usado, porque a bigorna do 1.7.10 calcula o custo pela raridade
 */
public record EnchantmentDefinition(Component description, HolderSet<Item> supported, int weight, int maxLevel,
    Cost minCost, Cost maxCost, int anvilCost) {

    /** Custo que cresce com o nível. */
    public record Cost(int base, int perLevelAboveFirst) {

        static final Codec<Cost> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                Codec.INT.fieldOf("base")
                    .forGetter(Cost::base),
                Codec.INT.fieldOf("per_level_above_first")
                    .forGetter(Cost::perLevelAboveFirst))
                .apply(i, Cost::new));

        int at(int level) {
            return base + perLevelAboveFirst * (level - 1);
        }
    }

    public static final Codec<EnchantmentDefinition> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            ComponentSerialization.CODEC.fieldOf("description")
                .forGetter(EnchantmentDefinition::description),
            RegistryCodecs.homogeneousList(Registries.ITEM)
                .fieldOf("supported_items")
                .forGetter(EnchantmentDefinition::supported),
            ExtraCodecs.intRange(1, 1024)
                .fieldOf("weight")
                .forGetter(EnchantmentDefinition::weight),
            ExtraCodecs.intRange(1, 255)
                .fieldOf("max_level")
                .forGetter(EnchantmentDefinition::maxLevel),
            Cost.CODEC.fieldOf("min_cost")
                .forGetter(EnchantmentDefinition::minCost),
            Cost.CODEC.fieldOf("max_cost")
                .forGetter(EnchantmentDefinition::maxCost),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("anvil_cost", 0)
                .forGetter(EnchantmentDefinition::anvilCost))
            .apply(i, EnchantmentDefinition::new));

    /** Põe o encantamento no jogo, com o número que a configuração guarda para ele. */
    public Enchantment create(ResourceLocation name) {
        net.minecraft.enchantment.Enchantment legacy = new Defined(EnchantmentIds.of(name), this);
        net.minecraft.enchantment.Enchantment.addToBookList(legacy);
        Enchantment enchantment = Enchantment.of(legacy);
        EnchantmentRegistry.INSTANCE.add(name, enchantment);
        return enchantment;
    }

    private boolean supports(ItemStack stack) {
        return supported.unwrapKey()
            .map(stack::is)
            .orElseGet(() -> supported.contains(stack.getItemHolder()));
    }

    private static final class Defined extends net.minecraft.enchantment.Enchantment {

        private final EnchantmentDefinition definition;

        Defined(int id, EnchantmentDefinition definition) {
            super(id, definition.weight, EnumEnchantmentType.all);
            this.definition = definition;
        }

        @Override
        public int getMaxLevel() {
            return definition.maxLevel;
        }

        @Override
        public int getMinEnchantability(int level) {
            return definition.minCost.at(level);
        }

        @Override
        public int getMaxEnchantability(int level) {
            return definition.maxCost.at(level);
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return EnchantmentRules.applyTo(stack) ? EnchantmentRules.supports(this, stack) : definition.supports(stack);
        }

        @Override
        public String getName() {
            String key = definition.description instanceof MutableComponent text ? text.getKey() : null;
            return key != null ? key : definition.description.getString();
        }
    }
}
