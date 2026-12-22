package com.simibubi.create.content.equipment.goggles;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.simibubi.create.AllItems;

import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.ArmorItem;
import com.akashic.modern.world.item.Equipable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.DispenserBlock;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class GogglesItem extends ModernItem implements Equipable {
	private static final List<Predicate<EntityPlayer>> IS_WEARING_PREDICATES = new ArrayList<>();

	static {
		addIsWearingPredicate(player -> AllItems.GOGGLES.isIn(player.getItemBySlot(EquipmentSlot.HEAD)));
	}

	public GogglesItem(ItemProperties properties) {
		super(properties);
		DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
	}

	@Override
	public EquipmentSlot getEquipmentSlot() {
		return EquipmentSlot.HEAD;
	}

	public InteractionResultHolder<ItemStack> use(World worldIn, EntityPlayer playerIn, InteractionHand handIn) {
		return swapWithEquipmentSlot(this, worldIn, playerIn, handIn);
	}

	public static boolean isWearingGoggles(EntityPlayer player) {
		for (Predicate<EntityPlayer> predicate : IS_WEARING_PREDICATES) {
			if (predicate.test(player)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Use this method to add custom entry points to the goggles overlay, e.g. custom
	 * armor, handheld alternatives, etc.
	 */
	public static synchronized void addIsWearingPredicate(Predicate<EntityPlayer> predicate) {
		IS_WEARING_PREDICATES.add(predicate);
	}
}
