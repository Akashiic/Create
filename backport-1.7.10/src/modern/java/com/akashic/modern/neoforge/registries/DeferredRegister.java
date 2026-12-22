package com.akashic.modern.neoforge.registries;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.resources.ResourceKey;

/** Lista de objetos a registrar quando chegar a vez do registro deles. */
public class DeferredRegister<T> {

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final Map<DeferredHolder<T, ? extends T>, Supplier<? extends T>> entries = new LinkedHashMap<>();
    private final Map<ResourceLocation, ResourceLocation> aliases = new LinkedHashMap<>();
    private Consumer<RegistryBuilder<T>> newRegistry;
    private boolean registered;
    private boolean done;

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = registryKey;
        this.namespace = namespace;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        return new DeferredRegister<>(key, namespace);
    }

    public static <T> DeferredRegister<T> create(ResourceLocation registryName, String modid) {
        return new DeferredRegister<>(ResourceKey.createRegistryKey(registryName), modid);
    }

    public static DataComponents createDataComponents(ResourceKey<Registry<DataComponentType<?>>> key, String modid) {
        return new DataComponents(key, modid);
    }

    public static DataComponents createDataComponents(String modid) {
        return createDataComponents(Registries.DATA_COMPONENT_TYPE, modid);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        return register(name, id -> supplier.get());
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> function) {
        if (done) throw new IllegalStateException(name + " chegou depois do registro de " + registryKey.location());
        ResourceLocation id = new ResourceLocation(namespace, name);
        DeferredHolder<T, I> holder = createHolder(registryKey, id);
        if (entries.putIfAbsent(holder, () -> function.apply(id)) != null)
            throw new IllegalArgumentException("Nome repetido em " + registryKey.location() + ": " + id);
        return holder;
    }

    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey,
        ResourceLocation name) {
        return DeferredHolder.create(registryKey, name);
    }

    /** Cria um registro novo com esta lista. */
    public Registry<T> makeRegistry(Consumer<RegistryBuilder<T>> consumer) {
        if (newRegistry != null) throw new IllegalStateException(registryKey.location() + " já foi criado");
        newRegistry = consumer;
        RegistryBuilder<T> builder = new RegistryBuilder<>(registryKey);
        consumer.accept(builder);
        return BuiltInRegistries.register(builder.create());
    }

    public Supplier<Registry<T>> getRegistry() {
        return () -> BuiltInRegistries.get(registryKey);
    }

    public void addAlias(ResourceLocation from, ResourceLocation to) {
        if (done) throw new IllegalStateException(from + " chegou depois do registro de " + registryKey.location());
        aliases.put(from, to);
    }

    public void register(IEventBus bus) {
        if (registered) throw new IllegalStateException("A lista de " + registryKey.location() + " já foi inscrita");
        registered = true;
        // O evento só passa pelos registros que existem.
        BuiltInRegistries.get(registryKey);
        bus.addListener(RegisterEvent.class, this::addEntries);
    }

    private void addEntries(RegisterEvent event) {
        if (event.getRegistryKey() != registryKey) return;
        done = true;
        Registry<T> registry = event.getRegistry(registryKey);
        aliases.forEach(registry::addAlias);
        entries.forEach(this::add);
    }

    @SuppressWarnings("unchecked")
    private <I extends T> void add(DeferredHolder<T, I> holder, Supplier<? extends T> supplier) {
        I value = (I) supplier.get();
        Registrar.register(registryKey, holder.getId(), (T) value);
        holder.bind(value);
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableSet(entries.keySet());
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return registryKey;
    }

    public ResourceLocation getRegistryName() {
        return registryKey.location();
    }

    public String getNamespace() {
        return namespace;
    }

    /** Lista de tipos de dado de item. */
    public static class DataComponents extends DeferredRegister<DataComponentType<?>> {

        protected DataComponents(ResourceKey<Registry<DataComponentType<?>>> key, String namespace) {
            super(key, namespace);
        }

        public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name,
            UnaryOperator<DataComponentType.Builder<D>> builder) {
            return register(
                name,
                () -> builder.apply(DataComponentType.builder())
                    .build());
        }
    }
}
