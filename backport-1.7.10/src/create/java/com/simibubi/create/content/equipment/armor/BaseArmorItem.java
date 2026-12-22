package com.simibubi.create.content.equipment.armor;

import com.akashic.modern.core.Holder;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.item.ArmorItem;
import com.akashic.modern.world.item.ArmorMaterial;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

import java.util.Locale;
import com.akashic.modern.world.item.ItemProperties;

public class BaseArmorItem extends ArmorItem {
	protected final ResourceLocation textureLoc;

	public BaseArmorItem(Holder<com.akashic.modern.world.item.ArmorMaterial> armorMaterial, ArmorItem.Type type, ItemProperties properties, ResourceLocation textureLoc) {
		super(armorMaterial, type, properties.stacksTo(1));
		this.textureLoc = textureLoc;
	}

	@Override
	public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, com.akashic.modern.world.item.ArmorMaterial.Layer layer, boolean innerModel) {
		return new ResourceLocation(String.format(Locale.ROOT, "%s:textures/models/armor/%s_layer_%d.png", textureLoc.getNamespace(), textureLoc.getPath(), slot == EquipmentSlot.LEGS ? 2 : 1));
	}
}
