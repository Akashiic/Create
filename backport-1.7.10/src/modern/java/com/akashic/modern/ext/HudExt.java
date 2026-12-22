package com.akashic.modern.ext;

/** Acesso ao que é protegido no {@code GuiIngame} do 1.7.10. */
public interface HudExt {

    /** Por quantos ticks o nome do item escolhido ainda aparece. Implementado no mixin. */
    default int modern$getToolHighlightTimer() {
        throw new AssertionError();
    }
}
