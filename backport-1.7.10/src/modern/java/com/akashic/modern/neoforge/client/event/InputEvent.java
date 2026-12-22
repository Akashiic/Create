package com.akashic.modern.neoforge.client.event;

import net.minecraft.client.settings.KeyBinding;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.InteractionHand;

/** Teclado e mouse, dentro e fora das telas. Os códigos são os do GLFW, como em {@code InputConstants}. */
public abstract class InputEvent extends Event {

    protected InputEvent() {}

    /** Um botão do mouse desceu ou subiu. */
    public abstract static class MouseButton extends InputEvent {

        private final int button;
        private final int action;
        private final int modifiers;

        protected MouseButton(int button, int action, int modifiers) {
            this.button = button;
            this.action = action;
            this.modifiers = modifiers;
        }

        public int getButton() {
            return button;
        }

        /** {@code InputConstants.PRESS} ou {@code RELEASE}. */
        public int getAction() {
            return action;
        }

        public int getModifiers() {
            return modifiers;
        }

        /** Antes de qualquer um. Cancelado, nem o jogo nem a tela aberta ficam sabendo. */
        public static class Pre extends MouseButton implements ICancellableEvent {

            public Pre(int button, int action, int modifiers) {
                super(button, action, modifiers);
            }
        }

        /** Depois de todos. */
        public static class Post extends MouseButton {

            public Post(int button, int action, int modifiers) {
                super(button, action, modifiers);
            }
        }
    }

    /** A roda do mouse girou fora das telas. Cancelado, o item escolhido não muda. */
    public static class MouseScrollingEvent extends InputEvent implements ICancellableEvent {

        private final double scrollDeltaX;
        private final double scrollDeltaY;
        private final double mouseX;
        private final double mouseY;
        private final boolean leftDown;
        private final boolean middleDown;
        private final boolean rightDown;

        public MouseScrollingEvent(double scrollDeltaX, double scrollDeltaY, boolean leftDown, boolean middleDown,
            boolean rightDown, double mouseX, double mouseY) {
            this.scrollDeltaX = scrollDeltaX;
            this.scrollDeltaY = scrollDeltaY;
            this.leftDown = leftDown;
            this.middleDown = middleDown;
            this.rightDown = rightDown;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
        }

        /** O 1.7.10 não lê a roda horizontal, então aqui vem sempre 0. */
        public double getScrollDeltaX() {
            return scrollDeltaX;
        }

        public double getScrollDeltaY() {
            return scrollDeltaY;
        }

        public boolean isLeftDown() {
            return leftDown;
        }

        public boolean isRightDown() {
            return rightDown;
        }

        public boolean isMiddleDown() {
            return middleDown;
        }

        public double getMouseX() {
            return mouseX;
        }

        public double getMouseY() {
            return mouseY;
        }
    }

    /** Uma tecla desceu, subiu ou está se repetindo. Vem depois de o jogo e a tela aberta a terem recebido. */
    public static class Key extends InputEvent {

        private final int key;
        private final int scanCode;
        private final int action;
        private final int modifiers;

        public Key(int key, int scanCode, int action, int modifiers) {
            this.key = key;
            this.scanCode = scanCode;
            this.action = action;
            this.modifiers = modifiers;
        }

        public int getKey() {
            return key;
        }

        public int getScanCode() {
            return scanCode;
        }

        /** {@code InputConstants.PRESS}, {@code RELEASE} ou {@code REPEAT}. */
        public int getAction() {
            return action;
        }

        public int getModifiers() {
            return modifiers;
        }
    }

    /** O jogador atacou, usou ou escolheu um bloco. Cancelado, nada acontece além do braço, se for para balançar. */
    public static class InteractionKeyMappingTriggered extends InputEvent implements ICancellableEvent {

        private final int button;
        private final KeyBinding keyMapping;
        private final InteractionHand hand;
        private boolean handSwing = true;

        public InteractionKeyMappingTriggered(int button, KeyBinding keyMapping, InteractionHand hand) {
            this.button = button;
            this.keyMapping = keyMapping;
            this.hand = hand;
        }

        public void setSwingHand(boolean value) {
            handSwing = value;
        }

        public boolean shouldSwingHand() {
            return handSwing;
        }

        /** Para usar e escolher vale a mão do clique; quem ataca é sempre a principal. */
        public InteractionHand getHand() {
            return hand;
        }

        public boolean isAttack() {
            return button == 0;
        }

        public boolean isUseItem() {
            return button == 1;
        }

        public boolean isPickBlock() {
            return button == 2;
        }

        public KeyBinding getKeyMapping() {
            return keyMapping;
        }
    }
}
