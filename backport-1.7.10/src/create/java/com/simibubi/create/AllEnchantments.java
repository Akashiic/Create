package com.simibubi.create;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.enchantment.Enchantment;

public class AllEnchantments {
	public static final ResourceKey<Enchantment>
			POTATO_RECOVERY = key("potato_recovery"),
			CAPACITY = key("capacity");

	private static ResourceKey<Enchantment> key(String name) {
		return ResourceKey.create(Registries.ENCHANTMENT, Create.asResource(name));
	}



}
