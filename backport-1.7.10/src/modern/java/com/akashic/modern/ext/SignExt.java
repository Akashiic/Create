package com.akashic.modern.ext;

import java.util.Arrays;

import net.minecraft.tileentity.TileEntitySign;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.level.block.entity.SignText;

/** A placa do 1.7.10 com os métodos do jogo moderno. Ela só tem texto na frente. */
public interface SignExt {

    /** Letras que cabem numa linha. O cliente recusa uma placa com mais do que isso. */
    int MAX_LETTERS = 15;

    private TileEntitySign sign() {
        return (TileEntitySign) this;
    }

    /** @param front falso para o verso, que no 1.7.10 está sempre vazio */
    default SignText getText(boolean front) {
        if (!front) return new SignText();
        return new SignText(
            Arrays.stream(sign().signText)
                .map(line -> (Component) Component.literal(line))
                .toList());
    }

    /** @return se a placa mudou */
    default boolean setText(SignText text, boolean front) {
        if (!front) return false;
        String[] lines = text.lines()
            .stream()
            .map(Component::getLegacy)
            .map(line -> line.length() > MAX_LETTERS ? line.substring(0, MAX_LETTERS) : line)
            .toArray(String[]::new);
        if (Arrays.equals(lines, sign().signText)) return false;
        System.arraycopy(lines, 0, sign().signText, 0, lines.length);
        sign().markDirty();
        return true;
    }

    default int getMaxTextLineWidth() {
        return 90;
    }
}
