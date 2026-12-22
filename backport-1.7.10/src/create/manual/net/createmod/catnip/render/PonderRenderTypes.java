package net.createmod.catnip.render;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.renderer.RenderType;

import net.createmod.ponder.Ponder;
import net.createmod.ponder.enums.PonderSpecialTextures;

/** Mesmos tipos do original, montados sobre o OpenGL do 1.7.10. */
public final class PonderRenderTypes {

    private static final RenderType OUTLINE_SOLID = RenderType.builder(Ponder.MOD_ID + ":outline_solid")
        .texture(PonderSpecialTextures.BLANK.getLocation())
        .diffuse()
        .build();
    private static final RenderType FLUID = RenderType.builder(Ponder.MOD_ID + ":fluid")
        .texture(TextureMap.locationBlocksTexture)
        .translucent()
        .build();
    private static final Map<ResourceLocation, RenderType> CULLED = new HashMap<>();
    private static final Map<ResourceLocation, RenderType> DOUBLE_SIDED = new HashMap<>();

    private PonderRenderTypes() {}

    public static RenderType outlineSolid() {
        return OUTLINE_SOLID;
    }

    public static RenderType outlineTranslucent(ResourceLocation texture, boolean cull) {
        return (cull ? CULLED : DOUBLE_SIDED).computeIfAbsent(texture, t -> {
            RenderType.Builder type = RenderType.builder(Ponder.MOD_ID + ":outline_translucent")
                .texture(t)
                .diffuse()
                .cutout(0.1F)
                .translucent()
                .noDepthWrite();
            return (cull ? type : type.noCull()).build();
        });
    }

    public static RenderType fluid() {
        return FLUID;
    }
}
