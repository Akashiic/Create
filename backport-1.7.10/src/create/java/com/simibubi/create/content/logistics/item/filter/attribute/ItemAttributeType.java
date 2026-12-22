package com.simibubi.create.content.logistics.item.filter.attribute;

import java.util.List;

import com.mojang.serialization.MapCodec;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface ItemAttributeType {
	ItemAttribute createAttribute();

	List<ItemAttribute> getAllAttributes(ItemStack stack, World level);

	MapCodec<? extends ItemAttribute> codec();

	StreamCodec<? super RegistryFriendlyByteBuf, ? extends ItemAttribute> streamCodec();
}
