package com.akashic.modern.neoforge.registries;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.ModLoadingContext;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.resources.ResourceKey;

/** Disparado uma vez para cada registro, na hora de registrar os objetos dele. */
public class RegisterEvent extends Event implements IModBusEvent {

    private final ResourceKey<? extends Registry<?>> registryKey;
    private final Registry<?> registry;

    public RegisterEvent(ResourceKey<? extends Registry<?>> registryKey, Registry<?> registry) {
        this.registryKey = registryKey;
        this.registry = registry;
    }

    /** Registra o objeto se for a vez do registro pedido; nas outras vezes não faz nada. */
    public <T> void register(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation name,
        Supplier<T> value) {
        if (this.registryKey == registryKey) Registrar.register(registryKey, name, value.get());
    }

    public <T> void register(ResourceKey<? extends Registry<T>> registryKey, Consumer<RegisterHelper<T>> consumer) {
        if (this.registryKey == registryKey)
            consumer.accept((name, value) -> Registrar.register(registryKey, name, value));
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registryKey;
    }

    public Registry<?> getRegistry() {
        return registry;
    }

    /** @return o registro, ou {@code null} se não for a vez dele */
    @SuppressWarnings("unchecked")
    public <T> Registry<T> getRegistry(ResourceKey<? extends Registry<T>> key) {
        return key == registryKey ? (Registry<T>) registry : null;
    }

    @Override
    public String toString() {
        return "RegisterEvent[" + registryKey.location() + "]";
    }

    @FunctionalInterface
    public interface RegisterHelper<T> {

        /** O nome fica no domínio do mod que está registrando. */
        default void register(String name, T value) {
            register(
                new ResourceLocation(
                    ModLoadingContext.get()
                        .getActiveNamespace(),
                    name),
                value);
        }

        default void register(ResourceKey<T> key, T value) {
            register(key.location(), value);
        }

        void register(ResourceLocation name, T value);
    }
}
