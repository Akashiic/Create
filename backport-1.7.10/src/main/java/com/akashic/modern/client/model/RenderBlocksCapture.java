package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.ForgeHooksClient;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.mixin.accessor.BlockAtlasAccessor;
import com.akashic.modern.mixin.accessor.TessellatorAccessor;
import com.akashic.modern.mixin.accessor.WorldPassAccessor;
import com.akashic.modern.world.level.block.state.BlockState;
import com.gtnewhorizon.gtnhlib.client.renderer.TessellatorManager;
import com.gtnewhorizons.angelica.rendering.celeritas.threading.RenderPassHelper;

import cpw.mods.fml.common.Loader;

/**
 * Colhe os vértices que um bloco escreve no Tessellator da thread. Pode ser chamado no meio do desenho de outro bloco,
 * como fazem os blocos que imitam os vizinhos: o que já estava escrito não muda.
 */
public final class RenderBlocksCapture implements LegacyBlockCapture {

    private static final boolean MANAGED = Loader.isModLoaded("gtnhlib");

    @Override
    public List<int[]> capture(BlockState state, IBlockAccess level, BlockPos pos, int pass, boolean allFaces) {
        Tessellator t = SmoothLight.tessellator();
        if (((TessellatorAccessor) t).modern$isDrawing()) return append(t, state, level, pos, pass, allFaces);
        // Assim um bloco que chame draw() por conta própria não desenha na tela.
        return MANAGED ? Managed.capture(this, state, level, pos, pass, allFaces)
            : fresh(t, state, level, pos, pass, allFaces);
    }

    private List<int[]> fresh(Tessellator t, BlockState state, IBlockAccess level, BlockPos pos, int pass,
        boolean allFaces) {
        TessellatorAccessor a = (TessellatorAccessor) t;
        t.startDrawingQuads();
        try {
            draw(t, state, level, pos, pass, allFaces);
            return a.modern$isDrawing() ? read(a, 0) : List.of();
        } finally {
            a.modern$setDrawing(false);
            a.modern$reset();
        }
    }

    private List<int[]> append(Tessellator t, BlockState state, IBlockAccess level, BlockPos pos, int pass,
        boolean allFaces) {
        TessellatorAccessor a = (TessellatorAccessor) t;
        int index = a.modern$getRawBufferIndex(), vertices = a.modern$getVertexCount(),
            added = a.modern$getAddedVertices(), color = a.modern$getColor(), brightness = a.modern$getBrightness();
        boolean hasColor = a.modern$hasColor(), hasTexture = a.modern$hasTexture(),
            hasBrightness = a.modern$hasBrightness(), hasNormals = a.modern$hasNormals();
        boolean meshing = SmoothLight.pauseMeshing(t);
        try {
            draw(t, state, level, pos, pass, allFaces);
            return read(a, index);
        } finally {
            SmoothLight.resumeMeshing(t, meshing);
            a.modern$setRawBufferIndex(index);
            a.modern$setVertexCount(vertices);
            a.modern$setAddedVertices(added);
            a.modern$setColor(color);
            a.modern$setBrightness(brightness);
            a.modern$setHasColor(hasColor);
            a.modern$setHasTexture(hasTexture);
            a.modern$setHasBrightness(hasBrightness);
            a.modern$setHasNormals(hasNormals);
        }
    }

    private static void draw(Tessellator t, BlockState state, IBlockAccess level, BlockPos pos, int pass,
        boolean allFaces) {
        TessellatorAccessor a = (TessellatorAccessor) t;
        double x = a.modern$getXOffset(), y = a.modern$getYOffset(), z = a.modern$getZOffset();
        int previous = ForgeHooksClient.getWorldRenderPass();
        t.setTranslation(-pos.getX(), -pos.getY(), -pos.getZ());
        t.setColorOpaque(255, 255, 255);
        Pass.set(pass);
        try {
            RenderBlocks renderer = new FlatRenderBlocks(level);
            renderer.renderAllFaces = allFaces;
            renderer.renderBlockByRenderType(state.getBlock(), pos.getX(), pos.getY(), pos.getZ());
        } finally {
            Pass.set(previous);
            t.setTranslation(x, y, z);
        }
    }

    private static List<int[]> read(TessellatorAccessor a, int from) {
        int[] raw = a.modern$getRawBuffer();
        List<int[]> quads = new ArrayList<>();
        for (int i = from; i + STRIDE * 4 <= a.modern$getRawBufferIndex(); i += STRIDE * 4)
            quads.add(Arrays.copyOfRange(raw, i, i + STRIDE * 4));
        return quads;
    }

    @Override
    public Collection<TextureAtlasSprite> sprites() {
        return ((BlockAtlasAccessor) Minecraft.getMinecraft()
            .getTextureMapBlocks()).modern$getSprites()
                .values();
    }

    /** Desenha sem luz suave, que é calculada depois por quem usa os quads. */
    private static final class FlatRenderBlocks extends RenderBlocks {

        FlatRenderBlocks(IBlockAccess level) {
            super(level);
        }

        @Override
        public boolean renderStandardBlockWithAmbientOcclusion(Block block, int x, int y, int z, float r, float g,
            float b) {
            return renderStandardBlockWithColorMultiplier(block, x, y, z, r, g, b);
        }

        @Override
        public boolean renderStandardBlockWithAmbientOcclusionPartial(Block block, int x, int y, int z, float r,
            float g, float b) {
            return renderStandardBlockWithColorMultiplier(block, x, y, z, r, g, b);
        }
    }

    // Classes à parte para só carregarem quando o mod existe.
    private static final class Managed {

        static List<int[]> capture(RenderBlocksCapture self, BlockState state, IBlockAccess level, BlockPos pos,
            int pass, boolean allFaces) {
            if (TessellatorManager.getLocal() == TessellatorManager.get())
                return self.fresh(TessellatorManager.getLocal(), state, level, pos, pass, allFaces);
            Tessellator t = TessellatorManager.startCapturingAndGet();
            try {
                return self.fresh(t, state, level, pos, pass, allFaces);
            } finally {
                TessellatorManager.stopCapturingToPooledQuads()
                    .clear();
            }
        }
    }

    private static final class Pass {

        static void set(int pass) {
            if (SmoothLight.AVAILABLE) Angelica.set(pass);
            else WorldPassAccessor.modern$setPass(pass);
        }
    }

    private static final class Angelica {

        // Fora da thread principal a Angelica guarda a passada por thread.
        static void set(int pass) {
            RenderPassHelper.setWorldRenderPass(pass);
        }
    }
}
