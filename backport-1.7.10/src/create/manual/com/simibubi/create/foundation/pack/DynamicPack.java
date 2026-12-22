// Escrito à mão: os pacotes de dados do port entregam o JSON direto, sem passar por arquivos em bytes.
package com.simibubi.create.foundation.pack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.server.packs.PackResources;
import com.akashic.modern.server.packs.PackType;

import com.google.gson.JsonElement;

public class DynamicPack implements PackResources {

    private final Map<ResourceLocation, JsonElement> files = new LinkedHashMap<>();
    private final String packId;

    public DynamicPack(String packId, PackType packType) {
        this.packId = packId;
    }

    /** O nome não leva a extensão. */
    public DynamicPack put(ResourceLocation location, JsonElement json) {
        files.put(location, json);
        return this;
    }

    @Override
    public void listJson(String folder, BiConsumer<ResourceLocation, JsonElement> found) {
        String prefix = folder + "/";
        files.forEach((name, json) -> {
            if (name.getResourcePath()
                .startsWith(prefix))
                found.accept(
                    new ResourceLocation(
                        name.getResourceDomain(),
                        name.getResourcePath()
                            .substring(prefix.length())),
                    json);
        });
    }

    @Override
    public String packId() {
        return packId;
    }
}
