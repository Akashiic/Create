package com.simibubi.create.content.schematics.client;

import com.akashic.modern.blaze3d.platform.Window;
import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.GuiGraphics;

public class SchematicHotbarSlotOverlay  {

	public void renderOn(GuiGraphics graphics, int slot) {
		Window mainWindow = Minecraft.getMinecraft().getWindow();
		int x = mainWindow.getGuiScaledWidth() / 2 - 88;
		int y = mainWindow.getGuiScaledHeight() - 19;
		RenderSystem.enableDepthTest();
		PoseStack ms = graphics.pose();
		ms.pushPose();
		ms.translate(0, 0, -300);
		AllGuiTextures.SCHEMATIC_SLOT.render(graphics, x + 20 * slot, y);
		ms.popPose();
	}

}
