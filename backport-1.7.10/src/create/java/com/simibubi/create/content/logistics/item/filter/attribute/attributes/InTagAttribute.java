package com.simibubi.create.content.logistics.item.filter.attribute.attributes;

import java.util.List;
import java.util.stream.Collectors;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.logistics.item.filter.attribute.AllItemAttributeTypes;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.ItemTags;
import com.akashic.modern.tags.TagKey;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public record InTagAttribute(TagKey<Item> tag) implements ItemAttribute {
	public static final MapCodec<InTagAttribute> CODEC = TagKey.codec(Registries.ITEM)
			.xmap(InTagAttribute::new, InTagAttribute::tag)
			.fieldOf("value");

	public static final StreamCodec<ByteBuf, InTagAttribute> STREAM_CODEC = CatnipStreamCodecBuilders.tagKey(Registries.ITEM)
		.map(InTagAttribute::new, InTagAttribute::tag);

	@Override
	public boolean appliesTo(ItemStack stack, World level) {
		return stack.is(tag);
	}

	@Override
	public String getTranslationKey() {
		return "in_tag";
	}

	@Override
	public Object[] getTranslationParameters() {
		return new Object[]{"#" + tag.location()};
	}

	@Override
	public ItemAttributeType getType() {
		return AllItemAttributeTypes.IN_TAG;
	}

	public static class Type implements ItemAttributeType {
		@Override
		public ItemAttribute createAttribute() {
			return new InTagAttribute(ItemTags.LOGS);
		}

		@Override
		public List<ItemAttribute> getAllAttributes(ItemStack stack, World level) {
			return stack.getTags()
				.map(InTagAttribute::new)
				.collect(Collectors.toList());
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
