package com.simibubi.create.content.kinetics.motor;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.phys.BlockHitResult;

public class KineticScrollValueBehaviour extends ScrollValueBehaviour {

	public KineticScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
		super(label, be, slot);
		withFormatter(v -> String.valueOf(Math.abs(v)));
	}

	@Override
	public ValueSettingsBoard createBoard(EntityPlayer player, BlockHitResult hitResult) {
		ImmutableList<Component> rows = ImmutableList.of(Component.literal("\u27f3")
			.withStyle(EnumChatFormatting.BOLD),
			Component.literal("\u27f2")
				.withStyle(EnumChatFormatting.BOLD));
		ValueSettingsFormatter formatter = new ValueSettingsFormatter(this::formatSettings);
		return new ValueSettingsBoard(label, 256, 32, rows, formatter);
	}

	@Override
	public void setValueSettings(EntityPlayer player, ValueSettings valueSetting, boolean ctrlHeld) {
		int value = Math.max(1, valueSetting.value());
		if (!valueSetting.equals(getValueSettings()))
			playFeedbackSound(this);
		setValue(valueSetting.row() == 0 ? -value : value);
	}

	@Override
	public ValueSettings getValueSettings() {
		return new ValueSettings(value < 0 ? 0 : 1, Math.abs(value));
	}

	public MutableComponent formatSettings(ValueSettings settings) {
		return CreateLang.number(Math.max(1, Math.abs(settings.value())))
			.add(CreateLang.text(settings.row() == 0 ? "\u27f3" : "\u27f2")
				.style(EnumChatFormatting.BOLD))
			.component();
	}

	@Override
	public String getClipboardKey() {
		return "Speed";
	}

}
