package com.akashic.modern.neoforge.client;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.Sheets;

/** Traduz a camada de um bloco no mundo para o tipo que o desenha fora dele. */
public final class RenderTypeHelper {

    private RenderTypeHelper() {}

    /** @param cull se as faces de trás somem também nos blocos translúcidos; no 1.7.10 elas sempre somem */
    public static RenderType getEntityRenderType(RenderType chunkType, boolean cull) {
        return chunkType == RenderType.translucent() ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet();
    }
}
