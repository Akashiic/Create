package com.akashic.modern.client.renderer;

import net.minecraft.client.renderer.texture.TextureMap;

/** Tipos que desenham peças de bloco com o sombreamento de entidade. */
public final class Sheets {

    private Sheets() {}

    public static RenderType solidBlockSheet() {
        return RenderType.entitySolid(TextureMap.locationBlocksTexture);
    }

    public static RenderType cutoutBlockSheet() {
        return RenderType.entityCutout(TextureMap.locationBlocksTexture);
    }

    public static RenderType translucentCullBlockSheet() {
        return RenderType.entityTranslucentCull(TextureMap.locationBlocksTexture);
    }

    public static RenderType translucentItemSheet() {
        return translucentCullBlockSheet();
    }
}
