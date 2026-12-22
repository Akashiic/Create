package com.akashic.modern.client.gui.components;

import java.util.function.Supplier;

import com.akashic.modern.client.gui.narration.NarrationElementOutput;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;

/** Botão comum. */
public class Button extends AbstractButton {

    public static final int DEFAULT_WIDTH = 150;
    public static final int DEFAULT_HEIGHT = 20;
    protected static final CreateNarration DEFAULT_NARRATION = Supplier::get;

    protected final OnPress onPress;
    protected final CreateNarration createNarration;

    protected Button(int x, int y, int width, int height, Component message, OnPress onPress,
        CreateNarration narration) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        createNarration = narration;
    }

    protected Button(Builder b) {
        this(b.x, b.y, b.width, b.height, b.message, b.onPress, b.narration);
        setTooltip(b.tooltip);
    }

    public static Builder builder(Component message, OnPress onPress) {
        return new Builder(message, onPress);
    }

    @Override
    public void onPress() {
        onPress.onPress(this);
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return createNarration.createNarrationMessage(() -> super.createNarrationMessage().copy());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    @FunctionalInterface
    public interface OnPress {

        void onPress(Button button);
    }

    @FunctionalInterface
    public interface CreateNarration {

        MutableComponent createNarrationMessage(Supplier<MutableComponent> normal);
    }

    public static class Builder {

        private final Component message;
        private final OnPress onPress;
        private Tooltip tooltip;
        private int x;
        private int y;
        private int width = DEFAULT_WIDTH;
        private int height = DEFAULT_HEIGHT;
        private CreateNarration narration = DEFAULT_NARRATION;

        public Builder(Component message, OnPress onPress) {
            this.message = message;
            this.onPress = onPress;
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder bounds(int x, int y, int width, int height) {
            return pos(x, y).size(width, height);
        }

        public Builder tooltip(Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder createNarration(CreateNarration narration) {
            this.narration = narration;
            return this;
        }

        public Button build() {
            return new Button(this);
        }
    }
}
