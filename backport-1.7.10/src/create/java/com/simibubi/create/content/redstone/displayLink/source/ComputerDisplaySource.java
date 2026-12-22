package com.simibubi.create.content.redstone.displayLink.source;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;

public class ComputerDisplaySource extends DisplaySource {

	@Override
	public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
		List<MutableComponent> components = new ArrayList<>();
		NBTTagList tag = context.sourceConfig().getList("ComputerSourceList", NBTBase.TAG_STRING);

		for (int i = 0; i < tag.size(); i++) {
			components.add(Component.literal(tag.getString(i)));
		}

		return components;
	}

	@Override
	public boolean shouldPassiveReset() {
		return false;
	}

}
