package net.createmod.catnip.config.ui;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.platform.GLFW;

import net.createmod.catnip.gui.UIRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.EditBox;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;

public class HintableTextFieldWidget extends EditBox {

	protected FontRenderer font;
	@Nullable
	private Component hint;

	public HintableTextFieldWidget(FontRenderer font, int x, int y, int width, int height) {
		super(font, x, y, width, height, CommonComponents.EMPTY);
		this.font = font;
		this.setMaxLength(128);
	}

	@Override
	public void setHint(Component hint) {
		this.hint = hint;
	}

	public void setHeight(int value) {
		this.height = value;
	}

	@Override
	public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		super.renderWidget(graphics, mouseX, mouseY, partialTicks);

		if (hint == null || hint.getString().isEmpty())
			return;

		if (!getValue().isEmpty())
			return;

		graphics.drawString(font, hint, getX() + 5, this.getY() + (this.height - 8) / 2, UIRenderHelper.COLOR_TEXT.getFirst().scaleAlpha(.6f).getRGB());
	}

	@Override
	public boolean mouseClicked(double x, double y, int button) {
		if (!isMouseOver(x, y))
			return false;

		if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			setValue("");
			return true;
		} else
			return super.mouseClicked(x, y, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (Minecraft.getMinecraft().gameSettings.keyBindInventory.matches(keyCode, scanCode)) {
			return true;
		}

		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}
