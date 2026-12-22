package com.akashic.modern.neoforge.client;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.Sheets;

<<<<<<< HEAD
/** Escolhe o desenho de entidade que corresponde a uma camada de bloco. */
=======
/** Traduz a camada de um bloco no mundo para o tipo que o desenha fora dele. */
>>>>>>> origin/claude/project-thread-g6geff
public final class RenderTypeHelper {

    private RenderTypeHelper() {}

<<<<<<< HEAD
    /** @param cull sem efeito: os tipos de bloco do port já escondem as faces de trás quando é translúcido */
    public static RenderType getEntityRenderType(RenderType chunkLayer, boolean cull) {
        return chunkLayer == RenderType.translucent() ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet();
=======
    /** @param cull se as faces de trás somem também nos blocos translúcidos; no 1.7.10 elas sempre somem */
    public static RenderType getEntityRenderType(RenderType chunkType, boolean cull) {
        return chunkType == RenderType.translucent() ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet();
>>>>>>> origin/claude/project-thread-g6geff
    }
}
