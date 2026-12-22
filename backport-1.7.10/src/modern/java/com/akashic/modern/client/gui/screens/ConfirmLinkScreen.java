package com.akashic.modern.client.gui.screens;

import java.util.List;
import java.util.function.Consumer;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.KeyboardHandler;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.Button;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.Mth;

/** Pergunta se pode abrir um endereço no navegador. */
public class ConfirmLinkScreen extends ModernScreen {

    private static final int WHITE = 0xFFFFFF;
    private static final int GAP = 20;
    private static final int BUTTON_WIDTH = 100;

    private final Consumer<Boolean> callback;
    private final String url;
    private final boolean trusted;
    private List<FormattedCharSequence> message = List.of();

    /** @param trusted se o endereço vem do próprio mod, e não de outro jogador */
    public ConfirmLinkScreen(Consumer<Boolean> callback, String url, boolean trusted) {
        super(Component.translatable(trusted ? "chat.link.confirmTrusted" : "chat.link.confirm"));
        this.callback = callback;
        this.url = url;
        this.trusted = trusted;
    }

    @Override
    protected void init() {
        message = font.split(Component.literal(url), width - 50);
        int y = Mth.clamp(messageTop() + messageHeight() + GAP, height / 6 + 96, height - 24);
        int x = width / 2 - BUTTON_WIDTH / 2;
        button("chat.link.open", x - 105, y, b -> callback.accept(true));
        button("chat.copy", x, y, b -> {
            KeyboardHandler.INSTANCE.setClipboard(url);
            callback.accept(false);
        });
        button("gui.cancel", x + 105, y, b -> callback.accept(false));
    }

    private void button(String key, int x, int y, Button.OnPress onPress) {
        addRenderableWidget(
            Button.builder(Component.translatable(key), onPress)
                .bounds(x, y, BUTTON_WIDTH, 20)
                .build());
    }

    private int messageHeight() {
        return message.size() * 9;
    }

    private int titleTop() {
        return Mth.clamp((height - messageHeight()) / 2 - GAP - 9, 10, 80);
    }

    private int messageTop() {
        return titleTop() + GAP;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, titleTop(), WHITE);
        int y = messageTop();
        for (FormattedCharSequence line : message) {
            graphics.drawCenteredString(font, line, width / 2, y, WHITE);
            y += 9;
        }
        if (!trusted) graphics
            .drawCenteredString(font, Component.translatable("chat.link.warning"), width / 2, y + 9, 0xFFCCCC);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_ESCAPE) {
            callback.accept(false);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
