package com.akashic.modern.world.item;

import net.minecraft.block.Block;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.item.crafting.Ingredient;

/** Material de uma ferramenta. */
public interface Tier {

    int getUses();

    float getSpeed();

    float getAttackDamageBonus();

    TagKey<Block> getIncorrectBlocksForDrops();

    int getEnchantmentValue();

    Ingredient getRepairIngredient();
}
