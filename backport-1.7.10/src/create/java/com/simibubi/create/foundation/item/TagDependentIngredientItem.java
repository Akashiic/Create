package com.simibubi.create.foundation.item;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.tags.TagKey;
import net.minecraft.item.Item;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class TagDependentIngredientItem extends ModernItem {

	private TagKey<Item> tag;

	public TagDependentIngredientItem(ItemProperties properties, TagKey<Item> tag) {
		super(properties);
		this.tag = tag;
	}

	public boolean shouldHide() {
		for (Holder<Item> ignored : BuiltInRegistries.ITEM.getTagOrEmpty(this.tag)) {
			return false; // at least 1 present
		}
		return true; // none present
	}

}
