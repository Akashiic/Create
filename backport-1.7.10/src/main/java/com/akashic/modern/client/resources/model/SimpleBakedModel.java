package com.akashic.modern.client.resources.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;

import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.core.Direction;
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
    private final Set<ChunkLayer> layers;
    private final boolean ambientOcclusion;
    private final boolean blockLight;
    private final TextureAtlasSprite particle;
    private final ItemTransforms transforms;
    private final Override override;

    private SimpleBakedModel(Builder b) {
        parts = List.copyOf(b.parts.values());
        layers = parts.stream()
            .map(Part::layer)
            .collect(Collectors.toUnmodifiableSet());
        ambientOcclusion = b.ambientOcclusion;
        blockLight = b.blockLight;
        particle = b.particle;
        transforms = b.transforms;
        override = b.override;
    }

    @java.lang.Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data,
        ChunkLayer layer) {
        if (parts.size() == 1) return layer == null || parts.get(0).layer == layer ? quads(parts.get(0), side) : List.of();
        List<BakedQuad> all = new ArrayList<>();
        for (Part part : parts) if (layer == null || part.layer == layer) all.addAll(quads(part, side));
        return all;
    }

    @java.lang.Override
    public Set<ChunkLayer> getLayers(BlockState state, ModelData data) {
        return layers;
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
        return true;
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
        TextureAtlasSprite particle;
        ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;
        Override override;

        public void add(ChunkLayer layer, Direction cull, BakedQuad quad) {
            Part part = parts.computeIfAbsent(
                layer,
                k -> new Part(layer, new ArrayList<>(), new EnumMap<>(Direction.class)));
            (cull == null ? part.unculled : part.culled.computeIfAbsent(cull, d -> new ArrayList<>())).add(quad);
        }

        public Builder ambientOcclusion(boolean v) {
            ambientOcclusion = v;
            return this;
        }

        public Builder blockLight(boolean v) {
            blockLight = v;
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
