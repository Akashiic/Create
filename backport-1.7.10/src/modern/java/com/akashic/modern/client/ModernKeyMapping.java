package com.akashic.modern.client;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import com.akashic.modern.blaze3d.platform.InputConstants;

/**
 * Ação do teclado criada pelo port. No 1.7.10 uma tecla aciona só a última ação registrada com ela; estas olham a tecla
 * por conta própria, então podem dividir Shift, Ctrl e Alt com o jogo e entre si sem que nenhuma deixe de funcionar.
 */
public class ModernKeyMapping extends KeyBinding {

    private static final List<ModernKeyMapping> ALL = new CopyOnWriteArrayList<>();

    private int clicks;

    public ModernKeyMapping(String description, int defaultKey, String category) {
        this(description, InputConstants.Type.KEYSYM, defaultKey, category);
    }

    public ModernKeyMapping(String description, InputConstants.Type type, int defaultKey, String category) {
        super(
            description,
            type.getOrCreate(defaultKey)
                .toLegacyBinding(),
            category);
        ALL.add(this);
        // Devolve a tecla à ação do jogo que a construção acabou de tirar do índice.
        KeyBinding.resetKeyBindingArrayAndHash();
    }

    /** Conta um toque para cada ação que usa a tecla. Chamado quando o jogo conta o dele. */
    public static void click(int legacyCode) {
        for (ModernKeyMapping key : ALL) if (legacyCode != 0 && key.getKeyCode() == legacyCode) key.clicks++;
    }

    @Override
    public boolean getIsKeyPressed() {
        return Minecraft.getMinecraft().currentScreen == null && isPhysicallyDown();
    }

    @Override
    public boolean isPressed() {
        if (clicks == 0) return false;
        clicks--;
        return true;
    }
}
