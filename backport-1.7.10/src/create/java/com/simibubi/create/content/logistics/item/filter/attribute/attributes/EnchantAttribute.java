package com.simibubi.create.content.logistics.item.filter.attribute.attributes;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.logistics.item.filter.attribute.AllItemAttributeTypes;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;

import com.akashic.modern.core.Holder;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.World;

public record EnchantAttribute(@Nullable Holder<Enchantment> enchantment) implements ItemAttribute {
	public static final MapCodec<EnchantAttribute> CODEC = Enchantment.CODEC
			.xmap(EnchantAttribute::new, EnchantAttribute::enchantment)
			.fieldOf("value");

	public static final StreamCodec<RegistryFriendlyByteBuf, EnchantAttribute> STREAM_CODEC = Enchantment.STREAM_CODEC
		.map(EnchantAttribute::new, EnchantAttribute::enchantment);

	@Override
	public boolean appliesTo(ItemStack itemStack, World level) {
		return EnchantmentHelper.getEnchantmentsForCrafting(itemStack).keySet().contains(enchantment);
	}

	@Override
	public String getTranslationKey() {
		return "has_enchant";
	}

	@Override
	public Object[] getTranslationParameters() {
		String parameter = "";
		if (enchantment != null)
			parameter = enchantment.value().description().getString();
		return new Object[]{parameter};
	}

	@Override
	public ItemAttributeType getType() {
		return AllItemAttributeTypes.HAS_ENCHANT;
	}

	public static class Type implements ItemAttributeType {
		@Override
		public ItemAttribute createAttribute() {
			return new EnchantAttribute(null);
		}

		@Override
		public List<ItemAttribute> getAllAttributes(ItemStack stack, World level) {
			List<ItemAttribute> list = new ArrayList<>();

			for (Holder<Enchantment> enchantmentHolder : EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet()) {
				list.add(new EnchantAttribute(enchantmentHolder));
			}

			return list;
		}

		@Override
		public MapCodec<? extends ItemAttribute> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<? super RegistryFriendlyByteBuf, ? extends ItemAttribute> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
