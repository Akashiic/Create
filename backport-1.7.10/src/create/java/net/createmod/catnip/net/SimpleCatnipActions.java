package net.createmod.catnip.net;

import net.createmod.catnip.config.ui.ConfigHelper;
import net.createmod.catnip.config.ui.ConfigModListScreen;
import net.createmod.catnip.config.ui.SubMenuConfigScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.chat.Component;

public class SimpleCatnipActions {

	public static void configScreen(String value) {
		if (value.isEmpty()) {
			ScreenOpener.open(new ConfigModListScreen(null));
			return;
		}

		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;

		if (player == null)
			return;

		ConfigHelper.ConfigPath configPath;
		try {
			configPath = ConfigHelper.ConfigPath.parse(value);
		} catch (IllegalArgumentException e) {
			player.displayClientMessage(Component.literal(e.getMessage()), false);
			return;
		}

		try {
			ScreenOpener.open(SubMenuConfigScreen.find(configPath));
		} catch (Exception e) {
			player.displayClientMessage(Component.literal("[Catnip]: ").withStyle(EnumChatFormatting.YELLOW).append(Component.translatable("catnip.util.unable_to_find_config.message").withStyle(EnumChatFormatting.WHITE)), false);
		}
	}

}
