package com.akashic.modern.server.packs;

import java.util.function.BiConsumer;

import net.minecraft.util.ResourceLocation;

import com.google.gson.JsonElement;

/** Arquivos de dados que não estão num jar, como as receitas que o Create monta ao carregar. */
public interface PackResources {

    String packId();

    /** Entrega os arquivos {@code data/<domínio>/<folder>/<nome>.json}, pelo domínio e {@code <nome>}. */
    void listJson(String folder, BiConsumer<ResourceLocation, JsonElement> found);
}
