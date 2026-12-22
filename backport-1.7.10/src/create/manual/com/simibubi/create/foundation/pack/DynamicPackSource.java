// Escrito à mão: no port um pacote é só os arquivos e a posição deles.
package com.simibubi.create.foundation.pack;

import java.util.function.Consumer;

import com.akashic.modern.server.packs.PackResources;
import com.akashic.modern.server.packs.PackType;
import com.akashic.modern.server.packs.repository.Pack;
import com.akashic.modern.server.packs.repository.RepositorySource;

public record DynamicPackSource(String packId, PackType packType, Pack.Position packPosition,
    PackResources packResources) implements RepositorySource {

    @Override
    public void loadPacks(Consumer<Pack> onLoad) {
        onLoad.accept(new Pack(packResources, packPosition));
    }
}
