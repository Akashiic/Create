package com.akashic.modern.ext;

import net.minecraft.client.settings.GameSettings;

import com.akashic.modern.client.CameraType;
import com.akashic.modern.client.GraphicsStatus;
import com.akashic.modern.client.OptionInstance;
import com.akashic.modern.world.entity.HumanoidArm;

/** Métodos do jogo moderno acrescentados a {@link GameSettings}. */
public interface OptionsExt {

    private GameSettings self() {
        return (GameSettings) this;
    }

    default CameraType getCameraType() {
        return CameraType.byLegacy(self().thirdPersonView);
    }

    default void setCameraType(CameraType type) {
        self().thirdPersonView = type.ordinal();
    }

    default OptionInstance<Boolean> bobView() {
        return new OptionInstance<>(() -> self().viewBobbing, v -> self().viewBobbing = v);
    }

    default OptionInstance<GraphicsStatus> graphicsMode() {
        return new OptionInstance<>(
            () -> self().fancyGraphics ? GraphicsStatus.FANCY : GraphicsStatus.FAST,
            v -> self().fancyGraphics = v != GraphicsStatus.FAST);
    }

    /** O 1.7.10 não deixa escolher a mão. */
    default OptionInstance<HumanoidArm> mainHand() {
        return new OptionInstance<>(() -> HumanoidArm.RIGHT, v -> {});
    }

    default OptionInstance<Integer> guiScale() {
        return new OptionInstance<>(() -> self().guiScale, v -> self().guiScale = v);
    }

    default OptionInstance<Boolean> forceUnicodeFont() {
        return new OptionInstance<>(() -> self().forceUnicodeFont, v -> self().forceUnicodeFont = v);
    }

    /** O fundo dos textos não é uma opção no 1.7.10; vale o que o jogo moderno usa de fábrica. */
    default float getBackgroundOpacity(float normal) {
        return normal;
    }

    default int getBackgroundColor(float normal) {
        return (int) (getBackgroundOpacity(normal) * 255) << 24;
    }

    default int getBackgroundColor(int normal) {
        return normal;
    }
}
