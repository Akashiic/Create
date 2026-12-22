package com.akashic.modern.client.model;

import java.util.Collection;
import java.util.List;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Quem faz um bloco do próprio 1.7.10, ou de outro mod, ser desenhado e guarda os vértices em vez de mandá-los para a
 * tela. O cliente do port instala a implementação.
 */
public interface LegacyBlockCapture {

    // Lugar de cada dado de um vértice, como o Tessellator os escreve.
    int STRIDE = 8;
    int U = 3;
    int V = 4;
    int COLOR = 5;
    int LIGHT = 7;

    /**
     * @param pass     0 para as partes opacas, 1 para as translúcidas
     * @param allFaces desenha também as faces cobertas pelos vizinhos
     * @return um vetor de quatro vértices por quad, com {@code pos} na origem
     */
    List<int[]> capture(BlockState state, IBlockAccess level, BlockPos pos, int pass, boolean allFaces);

    /** Todas as texturas do atlas de blocos. */
    Collection<TextureAtlasSprite> sprites();

    static LegacyBlockCapture get() {
        return Holder.instance;
    }

    static void install(LegacyBlockCapture capture) {
        Holder.instance = capture;
    }

    final class Holder {

        private static volatile LegacyBlockCapture instance = new LegacyBlockCapture() {

            @Override
            public List<int[]> capture(BlockState state, IBlockAccess level, BlockPos pos, int pass, boolean allFaces) {
                return List.of();
            }

            @Override
            public Collection<TextureAtlasSprite> sprites() {
                return List.of();
            }
        };

        private Holder() {}
    }
}
