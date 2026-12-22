package com.akashic.modern.world.level.block;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Constantes e cor do pó de redstone; o bloco é o {@code BlockRedstoneWire} do 1.7.10. */
public final class RedStoneWireBlock {

    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    private RedStoneWireBlock() {}

    /** Mesma conta que o jogo faz com a força do sinal, de 0 a 15. */
    public static int getColorForPower(int power) {
        float level = power / 15F;
        float r = level * 0.6F + (level > 0 ? 0.4F : 0.3F);
        float g = Mth.clamp(level * level * 0.7F - 0.5F, 0, 1);
        float b = Mth.clamp(level * level * 0.6F - 0.7F, 0, 1);
        return 0xFF000000 | (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255);
    }
}
