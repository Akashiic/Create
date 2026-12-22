package com.akashic.modern.neoforged.fml;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import com.akashic.modern.neoforged.bus.EventBus;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.config.ConfigTracker;
import com.akashic.modern.neoforged.fml.config.IConfigSpec;
import com.akashic.modern.neoforged.fml.config.ModConfig;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.neoforged.neoforgespi.language.IModInfo;

/** Um mod carregado: quem ele é, o barramento dele e o que ele registrou no carregador. */
public final class ModContainer {

    private final IModInfo info;
    private final IEventBus eventBus;
    private final Map<Class<?>, Supplier<?>> extensions = new IdentityHashMap<>();

    private ModContainer(IModInfo info, IEventBus eventBus) {
        this.info = info;
        this.eventBus = eventBus;
    }

    /** Mod que roda na camada moderna e tem barramento. */
    static ModContainer modern(IModInfo info) {
        return new ModContainer(info, new EventBus(info.getModId(), IModBusEvent.class::isAssignableFrom));
    }

    /** Mod comum do 1.7.10, que aparece aqui só para ser consultado. */
    static ModContainer legacy(IModInfo info) {
        return new ModContainer(info, null);
    }

    public String getModId() {
        return info.getModId();
    }

    public String getNamespace() {
        return info.getNamespace();
    }

    public IModInfo getModInfo() {
        return info;
    }

    /** @return {@code null} para os mods que não rodam na camada moderna */
    public IEventBus getEventBus() {
        return eventBus;
    }

    public void registerConfig(ModConfig.Type type, IConfigSpec spec) {
        ConfigTracker.INSTANCE.registerConfig(type, spec, this);
    }

    public void registerConfig(ModConfig.Type type, IConfigSpec spec, String fileName) {
        ConfigTracker.INSTANCE.registerConfig(type, spec, this, fileName);
    }

    /** Oferece ao jogo uma extensão deste mod, como a tela de configuração. */
    public <T extends IExtensionPoint> void registerExtensionPoint(Class<T> point, T extension) {
        extensions.put(point, () -> extension);
    }

    public <T extends IExtensionPoint> void registerExtensionPoint(Class<T> point, Supplier<T> extension) {
        extensions.put(point, extension);
    }

    @SuppressWarnings("unchecked")
    public <T extends IExtensionPoint> Optional<T> getCustomExtension(Class<T> point) {
        return Optional.ofNullable((T) extensions.getOrDefault(point, () -> null).get());
    }

    /** Entrega um evento do mod aos ouvintes de uma prioridade, com este mod como o ativo. */
    <T extends Event & IModBusEvent> void acceptEvent(EventPriority phase, T event) {
        if (eventBus == null) return;
        ModLoadingContext context = ModLoadingContext.get();
        ModContainer before = context.swapActiveContainer(this);
        try {
            eventBus.post(phase, event);
        } finally {
            context.swapActiveContainer(before);
        }
    }

    /** Entrega um evento do mod a todos os ouvintes dele. */
    public <T extends Event & IModBusEvent> void acceptEvent(T event) {
        for (EventPriority phase : EventPriority.values()) acceptEvent(phase, event);
    }

    @Override
    public String toString() {
        return "ModContainer[" + getModId() + "]";
    }
}
