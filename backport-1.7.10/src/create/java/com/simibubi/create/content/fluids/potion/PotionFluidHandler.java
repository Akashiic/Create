package com.simibubi.create.content.fluids.potion;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.fluids.potion.PotionFluid.BottleType;
import com.simibubi.create.foundation.fluid.FluidHelper;

import net.createmod.catnip.data.Pair;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import com.akashic.modern.world.effect.MobEffectUtil;
import net.minecraft.entity.ai.attributes.IAttribute;
import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;
import com.akashic.modern.world.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import net.minecraft.item.ItemPotion;
import com.akashic.modern.world.item.alchemy.Potion;
import com.akashic.modern.world.item.alchemy.PotionContents;
import com.akashic.modern.world.item.alchemy.Potions;
import com.akashic.modern.world.item.component.ItemAttributeModifiers;
import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.material.Fluids;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.crafting.DataComponentFluidIngredient;
import com.akashic.modern.neoforge.fluids.crafting.SizedFluidIngredient;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.alchemy.PotionItems;

public class PotionFluidHandler {
	private static final Component NO_EFFECT = Component.translatable("effect.none").withStyle(EnumChatFormatting.GRAY);

	public static boolean isPotionItem(ItemStack stack) {
		return stack.getItem() instanceof ItemPotion
			&& !(stack.getCraftingRemainingItem().getItem() instanceof BucketItem)
			&& !AllItemTags.NOT_POTION.matches(stack);
	}

	public static Pair<FluidStack, ItemStack> emptyPotion(ItemStack stack, boolean simulate) {
		FluidStack fluid = getFluidFromPotionItem(stack);
		if (!simulate)
			stack.shrink(1);
		return Pair.of(fluid, ItemStacks.of(Items.GLASS_BOTTLE));
	}

	public static SizedFluidIngredient potionIngredient(Holder<Potion> potion, int amount) {
		FluidStack stack = FluidHelper.copyStackWithAmount(PotionFluidHandler
			.getFluidFromPotionItem(PotionContents.createItemStack(Items.POTION, potion)), amount);
		return new SizedFluidIngredient(DataComponentFluidIngredient.of(false, stack), amount);
	}

	public static FluidStack getFluidFromPotionItem(ItemStack stack) {
		PotionContents potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		BottleType bottleTypeFromItem = bottleTypeFromItem(PotionItems.kind(stack));
		if (potion.is(Potions.WATER) && potion.customEffects().isEmpty() && bottleTypeFromItem == BottleType.REGULAR)
			return new FluidStack(Fluids.WATER, 250);
		FluidStack fluid = getFluidFromPotion(potion, bottleTypeFromItem, 250);
		fluid.set(AllDataComponents.POTION_FLUID_BOTTLE_TYPE, bottleTypeFromItem);
		return fluid;
	}

	public static FluidStack getFluidFromPotion(PotionContents potionContents, BottleType bottleType, int amount) {
		if (potionContents.is(Potions.WATER) && bottleType == BottleType.REGULAR)
			return new FluidStack(Fluids.WATER, amount);
		return PotionFluid.of(amount, potionContents, bottleType);
	}

	public static BottleType bottleTypeFromItem(Item item) {
		if (item == Items.LINGERING_POTION)
			return BottleType.LINGERING;
		if (item == Items.SPLASH_POTION)
			return BottleType.SPLASH;
		return BottleType.REGULAR;
	}

	public static ItemLike itemFromBottleType(BottleType type) {
		return switch (type) {
			case LINGERING -> Items.LINGERING_POTION;
			case SPLASH -> Items.SPLASH_POTION;
			default -> Items.POTION;
		};
	}

	public static int getRequiredAmountForFilledBottle(ItemStack stack, FluidStack availableFluid) {
		return 250;
	}

	public static ItemStack fillBottle(ItemStack stack, FluidStack availableFluid) {
		ItemStack potionStack = ItemStacks.of(itemFromBottleType(availableFluid.getOrDefault(AllDataComponents.POTION_FLUID_BOTTLE_TYPE, BottleType.REGULAR)));
		potionStack.set(DataComponents.POTION_CONTENTS, availableFluid.get(DataComponents.POTION_CONTENTS));
		return potionStack;
	}

	// Modified version of PotionContents#addPotionTooltip
	@SideOnly(Side.CLIENT)
	public static void addPotionTooltip(FluidStack fs, Consumer<Component> tooltipAdder, float durationFactor) {
		PotionContents contents = fs.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		Iterable<PotionEffect> effects = contents.getAllEffects();

		List<Pair<Holder<IAttribute>, AttributeModifier>> list = Lists.newArrayList();

		boolean flag = true;
		for (PotionEffect mobeffectinstance : effects) {
			flag = false;
			MutableComponent mutablecomponent = Component.translatable(mobeffectinstance.getDescriptionId());
			Holder<Potion> holder = mobeffectinstance.getEffect();
			holder.value().createModifiers(mobeffectinstance.getAmplifier(),
				(h, m) -> list.add(Pair.of(h, m)));
			if (mobeffectinstance.getAmplifier() > 0) {
				mutablecomponent.append(" ")
					.append(Component.translatable("potion.potency." + mobeffectinstance.getAmplifier()).getString());
			}

			if (!mobeffectinstance.endsWithin(20)) {
				mutablecomponent.append(" (")
					.append(MobEffectUtil.formatDuration(mobeffectinstance, durationFactor, Minecraft.getMinecraft().theWorld.tickRateManager().tickrate()))
					.append(")");
			}

			tooltipAdder.accept(mutablecomponent.withStyle(holder.value().getCategory().getTooltipFormatting()));
		}

		if (flag)
			tooltipAdder.accept(NO_EFFECT);

		if (!list.isEmpty()) {
			tooltipAdder.accept(CommonComponents.EMPTY);
			tooltipAdder.accept((Component.translatable("potion.whenDrank")).withStyle(EnumChatFormatting.DARK_PURPLE));

			for (Pair<Holder<IAttribute>, AttributeModifier> pair : list) {
				AttributeModifier attributemodifier = pair.getSecond();
				double d1 = attributemodifier.amount();
				double d0;
				if (attributemodifier.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_BASE
					&& attributemodifier.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
					d0 = attributemodifier.amount();
				} else {
					d0 = attributemodifier.amount() * 100.0D;
				}

				if (d1 > 0.0D) {
					tooltipAdder.accept((Component.translatable(
						"attribute.modifier.plus." + attributemodifier.operation().id(),
						ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d0),
						Component.translatable(pair.getFirst().value().getDescriptionId())))
						.withStyle(EnumChatFormatting.BLUE));
				} else if (d1 < 0.0D) {
					d0 = d0 * -1.0D;
					tooltipAdder.accept((Component.translatable(
						"attribute.modifier.take." + attributemodifier.operation().id(),
						ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d0),
						Component.translatable(pair.getFirst().value().getDescriptionId())))
						.withStyle(EnumChatFormatting.RED));
				}
			}
		}
	}
}
