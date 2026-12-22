package com.simibubi.create.foundation.blockEntity.behaviour;

import com.simibubi.create.content.equipment.clipboard.ClipboardCloneable;
import com.simibubi.create.foundation.utility.CreateLang;

import com.akashic.modern.core.Direction;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;


public interface ValueSettingsBehaviour extends ClipboardCloneable {

	record ValueSettings(int row, int value) {
		public MutableComponent format() {
			return CreateLang.number(value)
				.component();
		}
	}

	boolean testHit(Vec3 hit);

	boolean isActive();

	default boolean onlyVisibleWithWrench() {
		return false;
	}

	default void newSettingHovered(ValueSettings valueSetting) {}

	ValueBoxTransform getSlotPositioning();

	ValueSettingsBoard createBoard(EntityPlayer player, BlockHitResult hitResult);

	void setValueSettings(EntityPlayer player, ValueSettings valueSetting, boolean ctrlDown);

	ValueSettings getValueSettings();

	default boolean acceptsValueSettings() {
		return true;
	}

	@Override
	default String getClipboardKey() {
		return "Settings";
	}

	@Override
	default boolean writeToClipboard(HolderLookup.Provider registries, NBTTagCompound tag, Direction side) {
		if (!acceptsValueSettings())
			return false;
		ValueSettings valueSettings = getValueSettings();
		tag.putInt("Value", valueSettings.value());
		tag.putInt("Row", valueSettings.row());
		return true;
	}

	@Override
	default boolean readFromClipboard(HolderLookup.Provider registries, NBTTagCompound tag, EntityPlayer player, Direction side, boolean simulate) {
		if (!acceptsValueSettings())
			return false;
		if (!tag.contains("Value") || !tag.contains("Row"))
			return false;
		if (simulate)
			return true;
		setValueSettings(player, new ValueSettings(tag.getInt("Row"), tag.getInt("Value")), false);
		return true;
	}

	default void playFeedbackSound(BlockEntityBehaviour origin) {
		origin.getWorld()
			.playSound(null, origin.getPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.25f, 2f);
		origin.getWorld()
			.playSound(null, origin.getPos(), SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(), SoundSource.BLOCKS, 0.03f,
				1.125f);
	}

	default void onShortInteract(EntityPlayer player, InteractionHand hand, Direction side, BlockHitResult hitResult) {}

	default boolean bypassesInput(ItemStack mainhandItem) {
		return false;
	}

	default boolean mayInteract(EntityPlayer player) {
		return true;
	}

	default int netId() {
		return 0;
	}

}
