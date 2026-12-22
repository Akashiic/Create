package com.simibubi.create.content.processing.sequenced;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.ExtraCodecs;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.item.crafting.RecipeSerializer;

public class SequencedAssemblyRecipeSerializer implements RecipeSerializer<SequencedAssemblyRecipe> {
	private final MapCodec<SequencedAssemblyRecipe> CODEC = RecordCodecBuilder.mapCodec(
		i -> i.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(SequencedAssemblyRecipe::getIngredient),
			ProcessingOutput.CODEC.fieldOf("transitional_item").forGetter(r -> r.transitionalItem),
			SequencedRecipe.CODEC.listOf().fieldOf("sequence").forGetter(SequencedAssemblyRecipe::getSequence),
			ProcessingOutput.CODEC.listOf().fieldOf("results").forGetter(r -> r.resultPool),
			ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("loops", 1).forGetter(SequencedAssemblyRecipe::getLoops)
		).apply(i, (ingredient, transitionalItem, sequence, results, loops) -> {
			SequencedAssemblyRecipe recipe = new SequencedAssemblyRecipe(this);
			recipe.ingredient = ingredient;
			recipe.transitionalItem = transitionalItem;
			recipe.sequence.addAll(sequence);
			recipe.resultPool.addAll(results);
			recipe.loops = loops;

			for (int j = 0; j < recipe.sequence.size(); j++)
				sequence.get(j).initFromSequencedAssembly(recipe, j == 0);

			return recipe;
		})
	);

	public final StreamCodec<RegistryFriendlyByteBuf, SequencedAssemblyRecipe> STREAM_CODEC = StreamCodec.composite(
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.ingredient,
		CatnipStreamCodecBuilders.list(SequencedRecipe.STREAM_CODEC), SequencedAssemblyRecipe::getSequence,
		CatnipStreamCodecBuilders.list(ProcessingOutput.STREAM_CODEC), r -> r.resultPool,
		ProcessingOutput.STREAM_CODEC, r -> r.transitionalItem,
		ByteBufCodecs.VAR_INT, r -> r.loops,
		(ingredient, transitionalItem, sequence, results, loops) -> {
			SequencedAssemblyRecipe recipe = new SequencedAssemblyRecipe(this);
			recipe.ingredient = ingredient;
			recipe.getSequence().addAll(transitionalItem);
			recipe.resultPool.addAll(sequence);
			recipe.transitionalItem = results;
			recipe.loops = loops;
			return recipe;
		}
	);

	@Override
	public MapCodec<SequencedAssemblyRecipe> codec() {
		return CODEC;
	}

	@Override
	public StreamCodec<RegistryFriendlyByteBuf, SequencedAssemblyRecipe> streamCodec() {
		return STREAM_CODEC;
	}
}
