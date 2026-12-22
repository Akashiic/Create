package com.akashic.modern.neoforge.common.crafting;

import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.mojang.serialization.MapCodec;

/** Aceita os itens dos blocos de uma tag de blocos. */
public record BlockTagIngredient(TagKey<Block> tag) implements ICustomIngredient {

    public static final MapCodec<BlockTagIngredient> CODEC = ResourceLocation.CODEC
        .xmap(name -> TagKey.create(Registries.BLOCK, name), TagKey::location)
        .fieldOf("tag")
        .xmap(BlockTagIngredient::new, BlockTagIngredient::tag);

    @Override
    public boolean test(ItemStack stack) {
        return stack.getItem() instanceof ItemBlock item
            && TagManager.contains(tag, item.field_150939_a, item.getMetadata(stack.getItemDamage()));
    }

    @Override
    public Stream<ItemStack> getItems() {
        return TagManager.blockStacks(tag)
            .stream();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientType.BLOCK_TAG;
    }
}
