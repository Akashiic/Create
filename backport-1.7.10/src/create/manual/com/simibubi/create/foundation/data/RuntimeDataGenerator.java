// Escrito à mão: monta o JSON direto, porque o original passa pelas classes que geram os arquivos do Create. A parte das
// madeiras é a do original; oreDictionaryWoods é a do port, para as madeiras que dividem um item pelo metadata.
package com.simibubi.create.foundation.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.registries.BuiltInRegistries;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.recipe.Mods;
import com.simibubi.create.foundation.pack.DynamicPack;

public class RuntimeDataGenerator {
	// (1. variant_prefix, optional, can be null)stripped_(2. wood name)(3. type)(4. empty group)endofline
	private static final Pattern STRIPPED_WOODS_PREFIX_REGEX = Pattern.compile("(\\w*)??stripped_(\\w*)(_log|_wood|_stem|_hyphae|_block|(?<!_)wood)()$");
	// (1. wood name)(2. type)(3. variant_suffix, optional)_stripped(4. 2nd variant_suffix, optional)
	private static final Pattern STRIPPED_WOOD_SUFFIX_REGEX = Pattern.compile("(\\w*)(_log|_wood|_stem|_hyphae|_block|(?<!_)wood)(\\w*)_stripped(\\w*)");
	// startofline(not preceded by stripped_)(1. wood_name)(2. type)(3. (4. variant suffix), optional, that doesn't end in _stripped, can be null)endofline
	private static final Pattern NON_STRIPPED_WOODS_REGEX = Pattern.compile("^(?!stripped_)([a-z_]+)(_log|_wood|_stem|_hyphae|(?<!bioshroom)_block)(([a-z_]+)(?<!_stripped))?$");
	private static final Multimap<ResourceLocation, ResourceLocation> TAGS = LinkedHashMultimap.create();
	private static final Map<ResourceLocation, JsonElement> JSON_FILES = new LinkedHashMap<>();
	private static final Map<ResourceLocation, ResourceLocation> MISMATCHED_WOOD_NAMES = ImmutableMap.<ResourceLocation, ResourceLocation>builder()
		.put(Mods.ARS_N.asResource("blue_archwood"), Mods.ARS_N.asResource("archwood")) // Generate recipes for planks -> everything else
		//.put(Mods.UUE.asResource("chorus_cane"), Mods.UUE.asResource("chorus_nest")) // Has a weird setup with both normal and stripped planks, that it already provides cutting recipes for
		.put(Mods.DD.asResource("blooming"), Mods.DD.asResource("bloom"))
		.build();
	// e.g. quark:azalea_planks_stairs, botania:livingwood_planks_slab
	private static final Set<String> USES_PLANKS_IN_STAIRS_OR_SLAB_ID = ImmutableSet.<String>builder()
		.add(Mods.Q.getId())
		.add(Mods.BTN.getId())
		.build();

	public static void insertIntoPack(DynamicPack dynamicPack) {
		for (ResourceLocation itemId : BuiltInRegistries.ITEM.keySet()) {
			cuttingRecipes(itemId);
			washingRecipes(itemId);
		}
		oreDictionaryWoods();

		Create.LOGGER.info("Created {} recipes which will be injected into the game", JSON_FILES.size());
		JSON_FILES.forEach(dynamicPack::put);

		Create.LOGGER.info("Created {} tags which will be injected into the game", TAGS.size());
		for (Map.Entry<ResourceLocation, Collection<ResourceLocation>> tag : TAGS.asMap().entrySet()) {
			JsonArray values = new JsonArray();
			for (ResourceLocation item : tag.getValue()) {
				JsonObject entry = new JsonObject();
				entry.addProperty("id", item.toString());
				entry.addProperty("required", false);
				values.add(entry);
			}
			JsonObject file = new JsonObject();
			file.add("values", values);
			dynamicPack.put(tag.getKey().withPrefix("tags/item/"), file);
		}

		JSON_FILES.clear();
		TAGS.clear();
	}

	// logs/woods -> stripped variants
	// logs/woods both stripped and non stripped -> planks
	// planks -> stairs, slabs, fences, fence gates, doors, trapdoors, pressure plates, buttons and signs
	private static void cuttingRecipes(ResourceLocation itemId) {
		String path = itemId.getResourcePath();

		Matcher match = STRIPPED_WOODS_PREFIX_REGEX.matcher(path);
		boolean hasFoundMatch = match.find();
		boolean strippedInPrefix = hasFoundMatch;

		if (!hasFoundMatch) {
			match = STRIPPED_WOOD_SUFFIX_REGEX.matcher(path);
			hasFoundMatch = match.find();
		}

		// Last ditch attempt. Try to find logs without stripped variants
		boolean noStrippedVariant = false;
		if (!hasFoundMatch && !BuiltInRegistries.ITEM.containsKey(itemId.withPrefix("stripped_"))
			&& !BuiltInRegistries.ITEM.containsKey(itemId.withSuffix("_stripped"))) {
			match = NON_STRIPPED_WOODS_REGEX.matcher(path);
			hasFoundMatch = match.find();
			noStrippedVariant = true;
		}

		if (hasFoundMatch) {
			String prefix = strippedInPrefix && match.group(1) != null ? match.group(1) : "";
			String suffix = !strippedInPrefix && !noStrippedVariant ? match.group(3) + match.group(4) : "";
			String type = match.group(strippedInPrefix ? 3 : 2);
			ResourceLocation matched_name = itemId.withPath(match.group(strippedInPrefix ? 2 : 1));
			// re-add 'wood' to wood types such as Botania's livingwood
			ResourceLocation base = matched_name.withSuffix(type.equals("wood") ? "wood" : "");
			base = MISMATCHED_WOOD_NAMES.getOrDefault(base, base);
			ResourceLocation nonStrippedId = matched_name.withSuffix(type).withPrefix(prefix).withSuffix(suffix);
			ResourceLocation planksId = base.withSuffix("_planks");
			boolean usesPlanksForStairsOrSlabs = USES_PLANKS_IN_STAIRS_OR_SLAB_ID.contains(base.getResourceDomain());
			ResourceLocation stairsId = base.withSuffix(usesPlanksForStairsOrSlabs ? "_planks_stairs" : "_stairs");
			ResourceLocation slabId = base.withSuffix(usesPlanksForStairsOrSlabs ? "_planks_slab" : "_slab");
			ResourceLocation fenceId = base.withSuffix("_fence");
			ResourceLocation fenceGateId = base.withSuffix("_fence_gate");
			ResourceLocation doorId = base.withSuffix("_door");
			ResourceLocation trapdoorId = base.withSuffix("_trapdoor");
			ResourceLocation pressurePlateId = base.withSuffix("_pressure_plate");
			ResourceLocation buttonId = base.withSuffix("_button");
			ResourceLocation signId = base.withSuffix("_sign");
			// Bamboo, GotD whistlecane
			int planksCount = type.contains("block") ? 3 : 6;

			if (!noStrippedVariant) {
				// Catch mods like JNE that have a non-stripped log prefixed but not the stripped log
				if (BuiltInRegistries.ITEM.containsKey(nonStrippedId)) {
					simpleWoodRecipe(nonStrippedId, itemId);
				}
				simpleWoodRecipe(itemId, planksId, planksCount);
			} else if (BuiltInRegistries.ITEM.containsKey(planksId)) {
				ResourceLocation tag = Create.asResource("runtime_generated/compat/" + itemId.getResourceDomain() + "/" + base.getResourcePath());
				insertIntoTag(tag, itemId);

				cutting(tag.getResourceDomain(), "tag_" + tag.getResourcePath(), planksId.getResourcePath(), ingredient("tag", tag),
					result(planksId, planksCount));
			}

			if (!path.contains("_wood") && !path.contains("_hyphae") && BuiltInRegistries.ITEM.containsKey(planksId)) {
				simpleWoodRecipe(planksId, stairsId);
				simpleWoodRecipe(planksId, slabId, 2);
				simpleWoodRecipe(planksId, fenceId);
				simpleWoodRecipe(planksId, fenceGateId);
				simpleWoodRecipe(planksId, doorId);
				simpleWoodRecipe(planksId, trapdoorId);
				simpleWoodRecipe(planksId, pressurePlateId);
				simpleWoodRecipe(planksId, buttonId);
				simpleWoodRecipe(planksId, signId);
			}
		}
	}

	private static final String CONCRETE_POWDER = "_concrete_powder";

	private static void washingRecipes(ResourceLocation itemId) {
		// O bloco do pó não diz em que concreto vira; o nome diz.
		if (!itemId.getResourcePath().endsWith(CONCRETE_POWDER))
			return;
		ResourceLocation concrete = itemId.withPath((String p) -> p.substring(0, p.length() - "_powder".length()));
		if (BuiltInRegistries.ITEM.containsKey(concrete))
			recipe("splashing", itemId.getResourceDomain(), itemId.getResourcePath(), concrete.getResourcePath(), 0,
				ingredient("item", itemId), result(concrete, 1));
	}

	private static void insertIntoTag(ResourceLocation tag, ResourceLocation itemId) {
		if (BuiltInRegistries.ITEM.containsKey(itemId))
			TAGS.put(tag, itemId);
	}

	private static void simpleWoodRecipe(ResourceLocation inputId, ResourceLocation outputId) {
		simpleWoodRecipe(inputId, outputId, 1);
	}

	private static void simpleWoodRecipe(ResourceLocation inputId, ResourceLocation outputId, int amount) {
		if (BuiltInRegistries.ITEM.containsKey(outputId))
			cutting(inputId.getResourceDomain(), inputId.getResourcePath(), outputId.getResourcePath(),
				ingredient("item", inputId), result(outputId, amount));
	}

	/**
	 * No 1.7.10 as madeiras de um mod são metadata de um item só, com nomes que as regras de cima não reconhecem. O
	 * dicionário de minérios diz quais são troncos e tábuas, e a bancada diz o que sai de cada um.
	 */
	private static void oreDictionaryWoods() {
		for (ItemStack log : variants("logWood")) {
			ItemStack planks = isVanilla(log) ? null : craft(1, log);
			if (!isOre(planks, "plankWood"))
				continue;
			woodRecipe(log, planks, 6);
		}
		for (ItemStack planks : variants("plankWood")) {
			if (isVanilla(planks))
				continue;
			ItemStack stairs = craft(3, planks, null, null, planks, planks, null, planks, planks, planks);
			if (isOre(stairs, "stairWood") || blockOf(stairs) instanceof BlockStairs)
				woodRecipe(planks, stairs, 1);
			ItemStack slab = craft(3, planks, planks, planks);
			if (isOre(slab, "slabWood") || blockOf(slab) instanceof BlockSlab)
				woodRecipe(planks, slab, 2);
		}
	}

	/** As do jogo e as do Et Futurum têm nome moderno, e as regras de cima já cuidaram delas. */
	private static boolean isVanilla(ItemStack stack) {
		ResourceLocation name = Flattening.modernName(stack);
		return name != null && name.getResourceDomain().equals("minecraft");
	}

	private static List<ItemStack> variants(String ore) {
		List<ItemStack> found = new ArrayList<>();
		for (ItemStack stack : OreDictionary.getOres(ore)) {
			if (stack.getItem() == null)
				continue;
			if (stack.getItemDamage() != OreDictionary.WILDCARD_VALUE)
				found.add(stack);
			else if (!stack.getHasSubtypes())
				found.add(new ItemStack(stack.getItem()));
			else
				for (int meta = 0; meta < 16; meta++)
					found.add(new ItemStack(stack.getItem(), 1, meta));
		}
		return found;
	}

	private static boolean isOre(ItemStack stack, String ore) {
		if (stack == null || stack.getItem() == null)
			return false;
		for (int id : OreDictionary.getOreIDs(stack))
			if (OreDictionary.getOreName(id).equals(ore))
				return true;
		return false;
	}

	private static Block blockOf(ItemStack stack) {
		return stack == null || stack.getItem() == null ? null : Block.getBlockFromItem(stack.getItem());
	}

	private static ItemStack craft(int width, ItemStack... items) {
		InventoryCrafting grid = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return false;
			}
		}, 3, 3);
		for (int i = 0; i < items.length; i++)
			grid.setInventorySlotContents(i % width + i / width * 3, items[i] == null ? null : items[i].copyWithCount(1));
		return CraftingManager.getInstance().findMatchingRecipe(grid, null);
	}

	private static void woodRecipe(ItemStack input, ItemStack output, int amount) {
		ResourceLocation from = legacyName(input);
		ResourceLocation to = legacyName(output);
		JsonObject ingredient = ingredient("item", from);
		ingredient.addProperty("damage", input.getItemDamage());
		JsonObject result = result(to, amount);
		if (output.getItemDamage() != 0) {
			JsonObject components = new JsonObject();
			components.addProperty("minecraft:damage", output.getItemDamage());
			result.add("components", components);
		}
		cutting(from.getResourceDomain(), from.getResourcePath() + "_" + input.getItemDamage(),
			to.getResourcePath() + "_" + output.getItemDamage(), ingredient, result);
	}

	private static ResourceLocation legacyName(ItemStack stack) {
		return new ResourceLocation(Item.itemRegistry.getNameForObject(stack.getItem()));
	}

	private static JsonObject ingredient(String kind, ResourceLocation id) {
		JsonObject json = new JsonObject();
		json.addProperty(kind, id.toString());
		return json;
	}

	private static JsonObject result(ResourceLocation id, int count) {
		JsonObject json = new JsonObject();
		json.addProperty("id", id.toString());
		if (count != 1)
			json.addProperty("count", count);
		return json;
	}

	private static void cutting(String modid, String from, String to, JsonObject ingredient, JsonObject result) {
		recipe("cutting", modid, from, to, 50, ingredient, result);
	}

	private static void recipe(String type, String modid, String from, String to, int duration, JsonObject ingredient,
		JsonObject result) {
		JsonArray ingredients = new JsonArray();
		ingredients.add(ingredient);
		JsonArray results = new JsonArray();
		results.add(result);
		JsonObject json = new JsonObject();
		json.add("type", new JsonPrimitive(Create.asResource(type).toString()));
		json.add("ingredients", ingredients);
		if (duration != 0)
			json.addProperty("processing_time", duration);
		json.add("results", results);
		JSON_FILES.put(
			Create.asResource("recipe/" + type + "/runtime_generated/compat/" + modid + "/" + from + "_to_" + to), json);
	}
}
