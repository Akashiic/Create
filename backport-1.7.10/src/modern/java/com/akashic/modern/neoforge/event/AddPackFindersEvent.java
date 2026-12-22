package com.akashic.modern.neoforge.event;

import java.util.function.Consumer;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.server.packs.PackType;
import com.akashic.modern.server.packs.repository.RepositorySource;

/** Hora de oferecer arquivos de dados que não estão nos jars dos mods. */
public class AddPackFindersEvent extends Event implements IModBusEvent {

    private final PackType packType;
    private final Consumer<RepositorySource> sources;

    public AddPackFindersEvent(PackType packType, Consumer<RepositorySource> sources) {
        this.packType = packType;
        this.sources = sources;
    }

    public PackType getPackType() {
        return packType;
    }

    public void addRepositorySource(RepositorySource source) {
        sources.accept(source);
    }
}
