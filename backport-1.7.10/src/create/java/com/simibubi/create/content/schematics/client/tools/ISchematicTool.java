package com.simibubi.create.content.schematics.client.tools;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import net.createmod.catnip.render.SuperRenderTypeBuffer;
import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.world.phys.Vec3;

public interface ISchematicTool {

	public void init();
	public void updateSelection();

	public boolean handleRightClick();
	public boolean handleMouseWheel(double delta);

	public void renderTool(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera);
	public void renderOverlay(Gui gui, GuiGraphics graphics, float partialTicks, int width, int height);
	public void renderOnSchematic(PoseStack ms, SuperRenderTypeBuffer buffer);

}
