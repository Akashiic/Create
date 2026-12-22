package net.createmod.ponder.api.element;

import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.ui.PonderUI;
import com.akashic.modern.client.gui.GuiGraphics;

public interface PonderOverlayElement extends PonderElement {

	void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks);

}
