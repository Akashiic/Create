package com.akashic.modern.client.particle;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.IIcon;

/** Caco de um bloco ou de um item: um quarto do lado do desenho, tirado de um ponto qualquer dele. */
abstract class PieceParticle extends TextureSheetParticle {

    private final float left = rand.nextFloat() * 3 / 4;
    private final float top = rand.nextFloat() * 3 / 4;

    PieceParticle(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        gravity = 1;
        quadSize /= 2;
    }

    @Override
    protected float getU0() {
        return sprite.getU(left + 0.25F);
    }

    @Override
    protected float getU1() {
        return sprite.getU(left);
    }

    @Override
    protected float getV0() {
        return sprite.getV(top);
    }

    @Override
    protected float getV1() {
        return sprite.getV(top + 0.25F);
    }

    /** Outros mods podem usar ícones que não são da classe do jogo. */
    static TextureAtlasSprite sprite(IIcon icon) {
        return icon instanceof TextureAtlasSprite sprite ? sprite : new Wrapped(icon);
    }

    private static final class Wrapped extends TextureAtlasSprite {

        private final IIcon icon;

        Wrapped(IIcon icon) {
            super(icon.getIconName());
            this.icon = icon;
        }

        @Override
        public float getMinU() {
            return icon.getMinU();
        }

        @Override
        public float getMaxU() {
            return icon.getMaxU();
        }

        @Override
        public float getMinV() {
            return icon.getMinV();
        }

        @Override
        public float getMaxV() {
            return icon.getMaxV();
        }
    }
}
