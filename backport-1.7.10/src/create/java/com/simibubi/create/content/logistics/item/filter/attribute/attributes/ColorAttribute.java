package com.simibubi.create.content.logistics.item.filter.attribute.attributes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.logistics.item.filter.attribute.AllItemAttributeTypes;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import com.akashic.modern.client.resources.language.I18n;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.item.DyeColor;
import com.akashic.modern.world.item.FireworkRocketItem;
import com.akashic.modern.world.item.FireworkStarItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.component.FireworkExplosion;
import net.minecraft.world.World;

public record ColorAttribute(DyeColor color) implements ItemAttribute {
	public static final MapCodec<ColorAttribute> CODEC = DyeColor.CODEC
			.xmap(ColorAttribute::new, ColorAttribute::color)
			.fieldOf("value");

	public static final StreamCodec<ByteBuf, ColorAttribute> STREAM_CODEC = DyeColor.STREAM_CODEC
		.map(ColorAttribute::new, ColorAttribute::color);

	private static Collection<DyeColor> findMatchingDyeColors(ItemStack stack) {
		DyeColor color = DyeColor.getColor(stack);
		if (color != null)
			return Collections.singletonList(color);

		Set<DyeColor> colors = new HashSet<>();
		if (stack.has(DataComponents.FIREWORKS)) {
			if (stack.getItem() instanceof FireworkRocketItem || stack.getItem() instanceof FireworkStarItem) {
				List<FireworkExplosion> explosions = stack.get(DataComponents.FIREWORKS).explosions();
				for (FireworkExplosion explosion : explosions) {
					colors.addAll(getFireworkStarColors(explosion));
				}
			}
		}

		Arrays.stream(DyeColor.values()).filter(c -> RegisteredObjectsHelper.getKeyOrThrow(stack.getItem()).getPath().startsWith(c.getName() + "_")).forEach(colors::add);

		return colors;
	}

	private static Collection<DyeColor> getFireworkStarColors(FireworkExplosion explosion) {
		Set<DyeColor> colors = new HashSet<>();
		Arrays.stream(explosion.colors().toIntArray()).mapToObj(DyeColor::byFireworkColor).forEach(colors::add);
		Arrays.stream(explosion.fadeColors().toIntArray()).mapToObj(DyeColor::byFireworkColor).forEach(colors::add);
		return colors;
	}

	@Override
	public boolean appliesTo(ItemStack itemStack, World level) {
		return findMatchingDyeColors(itemStack).stream().anyMatch(color::equals);
	}

	@Override
	public String getTranslationKey() {
		return "color";
	}

	@Override
	public Object[] getTranslationParameters() {
		return new Object[]{I18n.get("color.minecraft." + color.getName())};
	}

	@Override
	public ItemAttributeType getType() {
		return AllItemAttributeTypes.HAS_COLOR;
	}

	public static class Type implements ItemAttributeType {
		@Override
		public ItemAttribute createAttribute() {
			return new ColorAttribute(DyeColor.PURPLE);
		}

		@Override
		public List<ItemAttribute> getAllAttributes(ItemStack stack, World level) {
			List<ItemAttribute> list = new ArrayList<>();

			for (DyeColor color : ColorAttribute.findMatchingDyeColors(stack)) {
				list.add(new ColorAttribute(color));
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
