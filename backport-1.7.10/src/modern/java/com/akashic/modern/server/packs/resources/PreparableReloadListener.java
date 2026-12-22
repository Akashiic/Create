package com.akashic.modern.server.packs.resources;

/** Avisado quando os arquivos do jogo são lidos de novo. */
public interface PreparableReloadListener {

    void reload(ResourceManager manager);
}
