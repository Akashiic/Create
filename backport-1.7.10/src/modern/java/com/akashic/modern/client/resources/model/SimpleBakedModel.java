package com.akashic.modern.client.resources.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;

import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemOverrides;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.state.BlockState;

/** Modelo fixo, vindo de JSON ou OBJ. Pode ter partes em camadas diferentes. */
public class SimpleBakedModel implements BakedModel {

    private record Part(ChunkLayer layer, List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled) {}

    /** Escolhe outro modelo conforme a pilha. */
    public interface Override {

        BakedModel resolve(ItemStack stack);
    }

    private final List<Part> parts;
    private final ChunkRenderTypeSet fixedTypes;
    private final boolean usesDefaultLayer;
    private final boolean ambientOcclusion;
    private final boolean blockLight;
    private final boolean gui3d;
    private final TextureAtlasSprite particle;
    private final ItemTransforms transforms;
    private final Override override;

    /** Um modelo na camada do próprio bloco, com as faces já prontas. */
    public static SimpleBakedModel of(List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled,
        boolean ambientOcclusion, boolean blockLight, boolean gui3d, TextureAtlasSprite particle,
        ItemTransforms transforms) {
        Builder b = new Builder().ambientOcclusion(ambientOcclusion)
            .blockLight(blockLight)
            .gui3d(gui3d)
            .particle(particle)
            .transforms(transforms);
        b.parts.put(ChunkLayer.DEFAULT, new Part(ChunkLayer.DEFAULT, unculled, culled));
        return b.build();
    }

    private SimpleBakedModel(Builder b) {
        parts = List.copyOf(b.parts.values());
        // Um modelo sem faces também tem camada: quem o embrulha pode desenhar outra coisa no lugar, como as camuflagens.
        usesDefaultLayer = parts.isEmpty() || b.parts.containsKey(ChunkLayer.DEFAULT);
        fixedTypes = ChunkRenderTypeSet.of(
            parts.stream()
                .filter(p -> p.layer != ChunkLayer.DEFAULT)
                .map(p -> p.layer.renderType())
                .toList());
        ambientOcclusion = b.ambientOcclusion;
        blockLight = b.blockLight;
        gui3d = b.gui3d;
        particle = b.particle;
        transforms = b.transforms;
        override = b.override;
    }

    /** Para modelos montados por código, todos na camada do bloco. */
    public SimpleBakedModel(List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled, boolean ambientOcclusion,
        boolean blockLight, boolean gui3d, TextureAtlasSprite particle, ItemTransforms transforms,
        ItemOverrides overrides) {
        this(
            new Builder().quads(unculled, culled)
                .ambientOcclusion(ambientOcclusion)
                .blockLight(blockLight)
                .gui3d(gui3d)
                .particle(particle)
                .transforms(transforms));
    }

    @java.lang.Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data,
        RenderType type) {
        // Sem um bloco não há camada com que comparar, e o jogo moderno entrega tudo.
        if (parts.size() == 1)
            return state == null || matches(parts.get(0), state, type) ? quads(parts.get(0), side) : List.of();
        List<BakedQuad> all = new ArrayList<>();
        for (Part part : parts) if (matches(part, state, type)) all.addAll(quads(part, side));
        return all;
    }

    @java.lang.Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, Random random, ModelData data) {
        if (!usesDefaultLayer) return fixedTypes;
        ChunkRenderTypeSet own = state == null ? ChunkRenderTypeSet.of(RenderType.cutout())
            : ItemBlockRenderTypes.getRenderLayers(state);
        return fixedTypes.isEmpty() ? own : ChunkRenderTypeSet.union(own, fixedTypes);
    }

    private static boolean matches(Part part, BlockState state, RenderType type) {
        if (type == null) return true;
        if (part.layer != ChunkLayer.DEFAULT) return part.layer.renderType() == type;
        return type == (state == null ? RenderType.cutout() : ItemBlockRenderTypes.getChunkRenderType(state));
    }

    private static List<BakedQuad> quads(Part part, Direction side) {
        return side == null ? part.unculled : part.culled.getOrDefault(side, List.of());
    }

    @java.lang.Override
    public boolean useAmbientOcclusion() {
        return ambientOcclusion;
    }

    @java.lang.Override
    public boolean isGui3d() {
        return gui3d;
    }

    @java.lang.Override
    public boolean usesBlockLight() {
        return blockLight;
    }

    @java.lang.Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @java.lang.Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @java.lang.Override
    public BakedModel resolve(ItemStack stack) {
        BakedModel other = override == null ? null : override.resolve(stack);
        return other == null ? this : other;
    }

    public static class Builder {

        private final Map<ChunkLayer, Part> parts = new EnumMap<>(ChunkLayer.class);
        boolean ambientOcclusion = true;
        boolean blockLight = true;
        boolean gui3d = true;
        TextureAtlasSprite particle;
        ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;
        Override override;

        public void add(ChunkLayer layer, Direction cull, BakedQuad quad) {
            Part part = parts.computeIfAbsent(
                layer,
                k -> new Part(layer, new ArrayList<>(), new EnumMap<>(Direction.class)));
            (cull == null ? part.unculled : part.culled.computeIfAbsent(cull, d -> new ArrayList<>())).add(quad);
        }

        Builder quads(List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled) {
            parts.put(ChunkLayer.DEFAULT, new Part(ChunkLayer.DEFAULT, unculled, culled));
            return this;
        }

        public Builder ambientOcclusion(boolean v) {
            ambientOcclusion = v;
            return this;
        }

        public Builder blockLight(boolean v) {
            blockLight = v;
            return this;
        }

        /** Falso para os itens planos. */
        public Builder gui3d(boolean v) {
            gui3d = v;
            return this;
        }

        public Builder particle(TextureAtlasSprite v) {
            particle = v;
            return this;
        }

        public Builder transforms(ItemTransforms v) {
            transforms = v;
            return this;
        }

        public Builder override(Override v) {
            override = v;
            return this;
        }

        public SimpleBakedModel build() {
            return new SimpleBakedModel(this);
        }
    }
}
