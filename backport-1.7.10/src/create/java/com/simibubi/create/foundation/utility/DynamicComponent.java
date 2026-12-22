package com.simibubi.create.foundation.utility;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.simibubi.create.Create;

import com.akashic.modern.commands.CommandSource;
import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentUtils;
import com.akashic.modern.network.chat.MutableComponent;
import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec2;
import com.akashic.modern.world.phys.Vec3;

public class DynamicComponent {

	private JsonElement rawCustomText;
	private Component parsedCustomText;

	public DynamicComponent() {}

	public void displayCustomText(World level, BlockPos pos, String tagElement) {
		if (tagElement == null)
			return;

		rawCustomText = getJsonFromString(tagElement);
		parsedCustomText = parseCustomText(level, pos, rawCustomText);
	}

	public boolean sameAs(String tagElement) {
		return isValid() && rawCustomText.equals(getJsonFromString(tagElement));
	}

	public boolean isValid() {
		return parsedCustomText != null && rawCustomText != null;
	}

	public String resolve() {
		return parsedCustomText.getString();
	}

	public MutableComponent get() {
		return parsedCustomText == null ? Component.empty() : parsedCustomText.copy();
	}

	public void read(BlockPos pos, NBTTagCompound nbt) {
		rawCustomText = getJsonFromString(nbt.getString("RawCustomText"));
		try {
			parsedCustomText = Component.Serializer.fromJson(nbt.getString("CustomText"));
		} catch (JsonParseException e) {
			parsedCustomText = null;
		}
	}

	public void write(NBTTagCompound nbt) {
		if (!isValid())
			return;

		nbt.putString("RawCustomText", rawCustomText.toString());
		nbt.putString("CustomText", Component.Serializer.toJson(parsedCustomText));
	}

	public static JsonElement getJsonFromString(String string) {
		try {
			return new JsonParser().parse(string);
		} catch (JsonParseException e) {
			return null;
		}
	}

	public static Component parseCustomText(World level, BlockPos pos, JsonElement customText) {
		if (!(level instanceof WorldServer serverLevel))
			return null;
		try {
			return ComponentUtils.updateForEntity(getCommandSource(serverLevel, pos),
				Component.Serializer.fromJson(customText), null, 0);
		} catch (JsonParseException | CommandSyntaxException e) {
			return null;
		}
	}

	// FIXME 1.21: checkover if it's still needed
	public static Component parseCustomText(World level, BlockPos pos, Component customText) {
		if (!(level instanceof WorldServer serverLevel))
			return null;
		try {
			return ComponentUtils.updateForEntity(getCommandSource(serverLevel, pos), customText, null, 0);
		} catch (JsonParseException | CommandSyntaxException e) {
			return null;
		}
	}

	public static CommandSourceStack getCommandSource(WorldServer level, BlockPos pos) {
		return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(pos), Vec2.ZERO, level, 2, Create.ID,
			Component.literal(Create.ID), level.getServer(), null);
	}

}
