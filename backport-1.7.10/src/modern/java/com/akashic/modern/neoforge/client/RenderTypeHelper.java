package com.akashic.modern.neoforge.client;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.Sheets;

/** Escolhe o desenho de entidade que corresponde a uma camada de bloco. */
public final class RenderTypeHelper {

    private RenderTypeHelper() {}

    /** @param cull sem efeito: os tipos de bloco do port já escondem as faces de trás quando é translúcido */
    public static RenderType getEntityRenderType(RenderType chunkLayer, boolean cull) {
        return chunkLayer == RenderType.translucent() ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet();
    }
}
