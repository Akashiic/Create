package net.createmod.ponder.api.element;

import net.createmod.ponder.api.level.PonderLevel;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;

public interface PonderSceneElement extends PonderElement {

	void renderFirst(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float pt);

	void renderLayer(PonderLevel world, MultiBufferSource buffer, RenderType type, GuiGraphics graphics, float pt);

	void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float pt);

}
