package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.client.model.data.ModelProperty;
import com.akashic.modern.world.level.EmptyBlockGetter;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Modelo de um bloco que não é do port, tirado do desenho que ele faz no 1.7.10. Cercas, trilhos e afins dependem dos
 * vizinhos, então os quads são colhidos na posição, em {@link #getModelData}; sem posição vale o bloco sozinho.
 */
public final class LegacyBlockModel implements BakedModel {

    private static final ModelProperty<Faces> FACES = new ModelProperty<>();
    private static final Direction[] SIDES = Direction.values();
    // Folga para as faces que outros mods afastam um pouco da borda.
    private static final float EDGE = 0.001F;
    // O quanto uma cor pode passar da claridade da face e ainda ser considerada sombreada por ela.
    private static final float SHADE_SLACK = 1.5F / 255;

    // Jeitos de desenhar do 1.7.10 cujos modelos modernos não têm sombra em lado nenhum: plantas em cruz, tocha, fogo, pó de
    // redstone, plantação, escada de mão, trepadeira, linha e planta de dois blocos.
    private static final Set<Integer> UNSHADED = Set.of(1, 2, 3, 5, 6, 8, 20, 30, 40);

    // Sprite de cada pedacinho do atlas já procurado.
    private static final Map<Long, TextureAtlasSprite> SPRITES = new ConcurrentHashMap<>();

    /** Quads por camada (opaca e translúcida) e por lado; o último lado é o dos que nunca somem. */
    private record Faces(List<List<BakedQuad>> lists) {

        List<BakedQuad> get(int pass, Direction side) {
            return lists.get(pass * (SIDES.length + 1) + (side == null ? SIDES.length : side.ordinal()));
        }
    }

    private final BlockState state;
    private final Block block;
    private volatile Faces alone;

    LegacyBlockModel(BlockState state) {
        this.state = state;
        block = state.getBlock();
    }

    static void clearCache() {
        SPRITES.clear();
    }

    @Override
    public ModelData getModelData(IBlockAccess level, BlockPos pos, BlockState state, ModelData data) {
        return data.derive()
            .with(FACES, capture(state, level, pos))
            .build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data, RenderType type) {
        Faces faces = data.get(FACES);
        if (faces == null) faces = alone();
        if (type == null) {
            List<BakedQuad> opaque = faces.get(0, side), translucent = faces.get(1, side);
            if (translucent.isEmpty()) return opaque;
            if (opaque.isEmpty()) return translucent;
            List<BakedQuad> all = new ArrayList<>(opaque);
            all.addAll(translucent);
            return all;
        }
        if (type == RenderType.translucent()) return faces.get(1, side);
        return type == RenderType.cutout() ? faces.get(0, side) : List.of();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, Random random, ModelData data) {
        boolean opaque = block.canRenderInPass(0), translucent = block.canRenderInPass(1);
        if (opaque && translucent) return ChunkRenderTypeSet.of(RenderType.cutout(), RenderType.translucent());
        return ChunkRenderTypeSet.of(translucent ? RenderType.translucent() : RenderType.cutout());
    }

    private Faces alone() {
        Faces f = alone;
        if (f == null) alone = f = capture(state, new Single(state), BlockPos.ZERO);
        return f;
    }

    private static Faces capture(BlockState state, IBlockAccess level, BlockPos pos) {
        boolean unshaded = UNSHADED.contains(
            state.getBlock()
                .getRenderType());
        List<List<BakedQuad>> lists = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            int first = lists.size();
            for (int i = 0; i <= SIDES.length; i++) lists.add(new ArrayList<>());
            if (!state.getBlock()
                .canRenderInPass(pass)) continue;
            for (int[] raw : LegacyBlockCapture.get()
                .capture(state, level, pos, pass, true)) {
                Direction normal = normal(raw);
                boolean flat = flat(raw, normal);
                lists
                    .get(first + (flat && atEdge(raw, normal) ? normal.ordinal() : SIDES.length))
                    .add(quad(raw, normal, !unshaded && (flat || normal == Direction.UP)));
            }
        }
        lists.replaceAll(List::copyOf);
        return new Faces(lists);
    }

    private static BakedQuad quad(int[] raw, Direction normal, boolean canShade) {
        // O 1.7.10 grava a cor já escurecida conforme o lado; aqui a claridade volta a ser de quem desenha.
        float shade = EmptyBlockGetter.INSTANCE.getShade(normal, true);
        boolean shaded = canShade && brightest(raw) <= shade + SHADE_SLACK;
        int[] data = new int[BakedQuad.STRIDE * 4];
        float u = 0, v = 0;
        for (int i = 0; i < 4; i++) {
            int from = i * LegacyBlockCapture.STRIDE, to = i * BakedQuad.STRIDE;
            System.arraycopy(raw, from, data, to, 3);
            data[to + BakedQuad.UV] = raw[from + LegacyBlockCapture.U];
            data[to + BakedQuad.UV + 1] = raw[from + LegacyBlockCapture.V];
            int color = raw[from + LegacyBlockCapture.COLOR];
            data[to + BakedQuad.COLOR] = shaded ? unshade(color, shade) : color;
            u += Float.intBitsToFloat(raw[from + LegacyBlockCapture.U]) / 4;
            v += Float.intBitsToFloat(raw[from + LegacyBlockCapture.V]) / 4;
        }
        return new BakedQuad(data, -1, normal, sprite(u, v), shaded);
    }

    private static float brightest(int[] raw) {
        int max = 0;
        for (int i = 0; i < 4; i++) {
            int c = raw[i * LegacyBlockCapture.STRIDE + LegacyBlockCapture.COLOR];
            max = Math.max(max, Math.max(c & 255, Math.max(c >> 8 & 255, c >> 16 & 255)));
        }
        return max / 255F;
    }

    private static int unshade(int color, float shade) {
        int r = Math.min(255, Math.round((color & 255) / shade));
        int g = Math.min(255, Math.round((color >> 8 & 255) / shade));
        int b = Math.min(255, Math.round((color >> 16 & 255) / shade));
        return color & 0xFF000000 | b << 16 | g << 8 | r;
    }

    private static float at(int[] raw, int vertex, int axis) {
        return Float.intBitsToFloat(raw[vertex * LegacyBlockCapture.STRIDE + axis]);
    }

    /** O lado para onde o quad mais aponta. */
    private static Direction normal(int[] raw) {
        float ax = at(raw, 2, 0) - at(raw, 0, 0), ay = at(raw, 2, 1) - at(raw, 0, 1), az = at(raw, 2, 2) - at(raw, 0, 2);
        float bx = at(raw, 3, 0) - at(raw, 1, 0), by = at(raw, 3, 1) - at(raw, 1, 1), bz = at(raw, 3, 2) - at(raw, 1, 2);
        return Direction.getNearest(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
    }

    private static boolean flat(int[] raw, Direction normal) {
        int axis = normal.getAxis()
            .ordinal();
        for (int i = 1; i < 4; i++) if (Math.abs(at(raw, i, axis) - at(raw, 0, axis)) > 1E-4F) return false;
        return true;
    }

    private static boolean atEdge(int[] raw, Direction normal) {
        float edge = normal.getAxisDirection()
            .getStep() > 0 ? 1 : 0;
        return Math.abs(
            at(
                raw,
                0,
                normal.getAxis()
                    .ordinal())
                - edge) < EDGE;
    }

    /** A textura que cobre este ponto do atlas. */
    private static TextureAtlasSprite sprite(float u, float v) {
        long key = (long) (u * 65536) << 32 | (long) (v * 65536);
        return SPRITES.computeIfAbsent(key, k -> {
            for (TextureAtlasSprite s : LegacyBlockCapture.get()
                .sprites()) {
                if (u >= s.getMinU() && u <= s.getMaxU() && v >= s.getMinV() && v <= s.getMaxV()) return s;
            }
            return ModelManager.INSTANCE.getSprite("missingno");
        });
    }

    @Override
    public boolean useAmbientOcclusion() {
        return block.getLightValue() == 0;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        // Lado norte: em troncos, fornalhas e afins é a textura que o jogo moderno também usa para os pedacinhos.
        if (block.getIcon(2, state.getMeta()) instanceof TextureAtlasSprite s) return s;
        return ModelManager.INSTANCE.getSprite("missingno");
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    /** Mundo com um bloco só, na origem. */
    private static final class Single extends EmptyBlockGetter {

        private final BlockState state;

        Single(BlockState state) {
            this.state = state;
        }

        @Override
        public Block getBlock(int x, int y, int z) {
            return isAirBlock(x, y, z) ? super.getBlock(x, y, z) : state.getBlock();
        }

        @Override
        public int getBlockMetadata(int x, int y, int z) {
            return isAirBlock(x, y, z) ? 0 : state.getMeta();
        }

        @Override
        public boolean isAirBlock(int x, int y, int z) {
            return (x | y | z) != 0;
        }
    }
}
