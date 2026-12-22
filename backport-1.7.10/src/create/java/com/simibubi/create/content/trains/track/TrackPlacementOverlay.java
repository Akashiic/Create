package com.simibubi.create.content.trains.track;

import com.akashic.modern.blaze3d.platform.Window;
import com.simibubi.create.foundation.mixin.accessor.GuiAccessor;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.theme.Color;
import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.LayeredDraw;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.GameType;

public class TrackPlacementOverlay implements LayeredDraw.Layer {
	public static final TrackPlacementOverlay INSTANCE = new TrackPlacementOverlay();

	@Override
	public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.gameSettings.hideGUI || mc.playerController.getPlayerMode() == GameType.SPECTATOR)
			return;
		if (TrackPlacement.hoveringPos == null)
			return;
		if (TrackPlacement.cached == null || TrackPlacement.cached.curve == null || !TrackPlacement.cached.valid)
			return;
		if (TrackPlacement.extraTipWarmup < 4)
			return;

		if (((GuiAccessor) mc.gui).create$getToolHighlightTimer() > 0)
			return;

		boolean active = mc.gameSettings.keyBindSprint.isDown();
        MutableComponent text = CreateLang.translateDirect("track.hold_for_smooth_curve", Component.keybind("key.sprint")
			.withStyle(active ? EnumChatFormatting.WHITE : EnumChatFormatting.GRAY));

		Window window = mc.getWindow();
		int x = (window.getGuiScaledWidth() - mc.fontRenderer.width(text)) / 2;
		int y = window.getGuiScaledHeight() - 61;
		Color color = new Color(0x4ADB4A).setAlpha(Mth.clamp((TrackPlacement.extraTipWarmup - 4) / 3f, 0.1f, 1));
		guiGraphics.drawString(mc.fontRenderer, text, x, y, color.getRGB(), false);

	}

}
