package com.simibubi.create.content.trains.schedule.destination;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.client.gui.components.EditBox;
import com.akashic.modern.network.chat.Component;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class TextScheduleInstruction extends ScheduleInstruction {

	protected String getLabelText() {
		return textData("Text");
	}

	@Override
	public List<Component> getTitleAs(String type) {
		return ImmutableList.of(CreateLang.translateDirect("schedule." + type + "." + getId().getPath() + ".summary")
			.withStyle(EnumChatFormatting.GOLD), CreateLang.translateDirect("generic.in_quotes", Component.literal(getLabelText())));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void initConfigurationWidgets(ModularGuiLineBuilder builder) {
		builder.addTextInput(0, 121, (e, t) -> modifyEditBox(e), "Text");
	}

	@SideOnly(Side.CLIENT)
	protected void modifyEditBox(EditBox box) {}

}
