package com.akashic.modern.world.item;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.item.crafting.Ingredient;

import net.minecraft.block.Block;

/** Material de uma ferramenta. */
public interface Tier {

    int getUses();

    float getSpeed();

    float getAttackDamageBonus();

    TagKey<Block> getIncorrectBlocksForDrops();

    int getEnchantmentValue();

    Ingredient getRepairIngredient();
}
