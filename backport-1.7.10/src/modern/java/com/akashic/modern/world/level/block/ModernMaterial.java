package com.akashic.modern.world.level.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/**
 * Material dos blocos do port. O jogo moderno não tem materiais, então estes não ativam nenhum caso especial do 1.7.10
 * (como a picareta ser rápida em tudo que é de pedra): ferramentas, som e empurrão vêm das propriedades de cada bloco.
 */
final class ModernMaterial extends Material {

    static final Material SOLID = new ModernMaterial(true);
    static final Material NON_SOLID = new ModernMaterial(false);

    private final boolean solid;

    private ModernMaterial(boolean solid) {
        super(MapColor.airColor);
        this.solid = solid;
    }

    @Override
    public boolean isSolid() {
        return solid;
    }

    @Override
    public boolean blocksMovement() {
        return solid;
    }

    @Override
    public boolean getCanBlockGrass() {
        return solid;
    }
}
