package com.simibubi.create.content.schematics.client.tools;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import net.createmod.catnip.render.SuperRenderTypeBuffer;
import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.world.phys.Vec3;

public abstract class PlacementToolBase extends SchematicToolBase {

	@Override
	public void init() {
		super.init();
	}

	@Override
	public void updateSelection() {
		super.updateSelection();
	}

	@Override
	public void renderTool(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera) {
		super.renderTool(ms, buffer, camera);
	}

	@Override
	public void renderOverlay(Gui gui, GuiGraphics graphics, float partialTicks, int width, int height) {
		super.renderOverlay(gui, graphics, partialTicks, width, height);
	}

	@Override
	public boolean handleMouseWheel(double delta) {
		return false;
	}

	@Override
	public boolean handleRightClick() {
		return false;
	}

}
