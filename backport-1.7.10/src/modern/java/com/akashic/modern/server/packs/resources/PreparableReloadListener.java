package com.akashic.modern.server.packs.resources;

/**
 * Alguém que quer ser avisado quando os recursos ou os dados são carregados. O jogo moderno divide a carga em etapas
 * paralelas; aqui há uma só, na linha principal.
 */
public interface PreparableReloadListener {

    void reload(ResourceManager manager);

    default String getName() {
        return getClass().getSimpleName();
    }
}
