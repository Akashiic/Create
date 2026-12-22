package com.simibubi.create.content.equipment.armor;

import com.simibubi.create.Create;
import com.akashic.modern.world.item.ItemProperties;

public class CardboardArmorItem extends BaseArmorItem {
	public CardboardArmorItem(Type type, ItemProperties properties) {
		super(AllArmorMaterials.CARDBOARD, type, properties, Create.asResource("cardboard"));
	}
}
