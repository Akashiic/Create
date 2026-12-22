package com.simibubi.create.foundation.render;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.renderer.RenderType;
import com.simibubi.create.Create;

/** Mesmos tipos do original, montados sobre o OpenGL do 1.7.10. */
public final class RenderTypes {

    private static final RenderType ENTITY_SOLID_BLOCK_MIPPED = block("entity_solid_block_mipped").diffuse()
        .build();
    private static final RenderType ENTITY_CUTOUT_BLOCK_MIPPED = block("entity_cutout_block_mipped").diffuse()
        .cutout(0.1F)
        .build();
    private static final RenderType ENTITY_TRANSLUCENT_BLOCK_MIPPED = block("entity_translucent_block_mipped").diffuse()
        .cutout(0.1F)
        .translucent()
        .build();
    private static final RenderType ADDITIVE = block("additive").additive()
        .noCull()
        .build();
    private static final RenderType ITEM_GLOWING_SOLID = block("item_glowing_solid").build();
    private static final RenderType ITEM_GLOWING_TRANSLUCENT = block("item_glowing_translucent").translucent()
        .build();
    private static final Map<ResourceLocation, RenderType> CHAINS = new HashMap<>();
    private static final Map<ResourceLocation, RenderType> TRAIN_MAPS = new HashMap<>();

    public static final BiFunction<ResourceLocation, Boolean, RenderType> TRAIN_MAP = (texture,
        linear) -> TRAIN_MAPS.computeIfAbsent(
            texture,
            t -> RenderType.builder("create_train_map")
                .texture(t)
                .cutout(0.1F)
                .build());

    private RenderTypes() {}

    private static RenderType.Builder block(String name) {
        return RenderType.builder(Create.ID + ":" + name)
            .texture(TextureMap.locationBlocksTexture);
    }

    public static RenderType entitySolidBlockMipped() {
        return ENTITY_SOLID_BLOCK_MIPPED;
    }

    public static RenderType entityCutoutBlockMipped() {
        return ENTITY_CUTOUT_BLOCK_MIPPED;
    }

    public static RenderType entityTranslucentBlockMipped() {
        return ENTITY_TRANSLUCENT_BLOCK_MIPPED;
    }

    public static RenderType additive() {
        return ADDITIVE;
    }

    public static RenderType itemGlowingSolid() {
        return ITEM_GLOWING_SOLID;
    }

    public static RenderType itemGlowingTranslucent() {
        return ITEM_GLOWING_TRANSLUCENT;
    }

    public static RenderType chain(ResourceLocation texture) {
        return CHAINS.computeIfAbsent(
            texture,
            t -> RenderType.builder("chain_conveyor_chain")
                .texture(t)
                .cutout(0.5F)
                .build());
    }
}
