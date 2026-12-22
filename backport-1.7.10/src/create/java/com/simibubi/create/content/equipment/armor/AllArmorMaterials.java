package com.simibubi.create.content.equipment.armor;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.item.ArmorItem;
import com.akashic.modern.world.item.ArmorMaterial;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.registries.DeferredRegister;


public class AllArmorMaterials {
	private static final DeferredRegister<com.akashic.modern.world.item.ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, Create.ID);

	public static final Holder<com.akashic.modern.world.item.ArmorMaterial> COPPER = register(
				"copper",
				new int[] { 2, 4, 3, 1, 4 },
				7,
				AllSoundEvents.COPPER_ARMOR_EQUIP.getMainEventHolder(),
				0.0F,
				0.0F,
				() -> Ingredient.of(Items.COPPER_INGOT)
			);

	public static final Holder<com.akashic.modern.world.item.ArmorMaterial> CARDBOARD = register(
				"cardboard",
				new int[] { 1, 1, 1, 1, 2 },
				4,
				SoundEvents.ARMOR_EQUIP_LEATHER,
				0.0F,
				0.0F,
				() -> Ingredient.of(AllItems.CARDBOARD)
	);

	private static Holder<com.akashic.modern.world.item.ArmorMaterial> register(
			String name,
			int[] defense,
			int enchantmentValue,
			Holder<SoundEvent> equipSound,
			float toughness,
			float knockbackResistance,
			Supplier<Ingredient> repairIngredient
	) {
		List<com.akashic.modern.world.item.ArmorMaterial.Layer> list = List.of(new com.akashic.modern.world.item.ArmorMaterial.Layer(Create.asResource(name)));
		return register(name, defense, enchantmentValue, equipSound, toughness, knockbackResistance, repairIngredient, list);
	}

	private static Holder<com.akashic.modern.world.item.ArmorMaterial> register(
			String name,
			int[] defense,
			int enchantmentValue,
			Holder<SoundEvent> equipSound,
			float toughness,
			float knockbackResistance,
			Supplier<Ingredient> repairIngridient,
			List<com.akashic.modern.world.item.ArmorMaterial.Layer> layers
	) {
		EnumMap<ArmorItem.Type, Integer> enummap = new EnumMap<>(ArmorItem.Type.class);

		for (ArmorItem.Type armoritem$type : ArmorItem.Type.values()) {
			enummap.put(armoritem$type, defense[armoritem$type.ordinal()]);
		}

		return ARMOR_MATERIALS.register(name,
				() -> new com.akashic.modern.world.item.ArmorMaterial(enummap, enchantmentValue, equipSound, repairIngridient, layers, toughness, knockbackResistance)
		);
	}
	public static void register(IEventBus eventBus) {
		ARMOR_MATERIALS.register(eventBus);
	}
}
