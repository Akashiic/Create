package com.simibubi.create.foundation.utility;

import com.simibubi.create.Create;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.fml.util.thread.EffectiveSide;

/** Deprecated so simi doensn't forget to remove debug calls **/
@SideOnly(Side.CLIENT)
public class Debug {

	@Deprecated
	public static void debugChat(String message) {
		if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.displayClientMessage(Component.literal(message), false);
        }
	}

	@Deprecated
	public static void debugChatAndShowStack(String message, int depth) {
		if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.displayClientMessage(Component.literal(message).append("@")
                .append(debugStack(depth)), false);
        }
	}

	@Deprecated
	public static void debugMessage(String message) {
		if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.displayClientMessage(Component.literal(message), true);
        }
	}

	@Deprecated
	public static void log(String message) {
		Create.LOGGER.info(message);
	}

	@Deprecated
	public static String getLogicalSide() {
		return EffectiveSide.get()
			.isClient() ? "CL" : "SV";
	}

	@Deprecated
	public static Component debugStack(int depth) {
		StackTraceElement[] stackTraceElements = Thread.currentThread()
			.getStackTrace();
		MutableComponent text = Component.literal("[")
			.append(Component.literal(getLogicalSide()).withStyle(EnumChatFormatting.GOLD))
			.append("] ");
		for (int i = 1; i < depth + 2 && i < stackTraceElements.length; i++) {
			StackTraceElement e = stackTraceElements[i];
			if (e.getClassName()
				.equals(Debug.class.getName()))
				continue;
			text.append(Component.literal(e.getMethodName()).withStyle(EnumChatFormatting.YELLOW))
				.append(", ");
		}
		return text.append(Component.literal(" ...").withStyle(EnumChatFormatting.GRAY));
	}

	@Deprecated
	public static void markTemporary() {}

}
