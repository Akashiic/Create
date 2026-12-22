package com.akashic.modern.neoforge.registries;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;

/** Monta um registro novo. */
public class RegistryBuilder<T> {

    @FunctionalInterface
    public interface AddCallback<T> {

        void onAdd(Registry<T> registry, int id, ResourceKey<T> key, T value);
    }

    /** Avisa que o registro está completo. */
    @FunctionalInterface
    public interface BakeCallback<T> {

        void onBake(Registry<T> registry);
    }

    private final ResourceKey<? extends Registry<T>> key;
    private final List<AddCallback<T>> onAdd = new ArrayList<>();
    private final List<BakeCallback<T>> onBake = new ArrayList<>();
    private ResourceLocation defaultKey;
    private int maxId = Integer.MAX_VALUE;
    private boolean sync;

    public RegistryBuilder(ResourceKey<? extends Registry<T>> key) {
        this.key = key;
    }

    /** Objeto devolvido no lugar dos que não existem. */
    public RegistryBuilder<T> defaultKey(ResourceLocation name) {
        defaultKey = name;
        return this;
    }

    public RegistryBuilder<T> defaultKey(ResourceKey<T> key) {
        return defaultKey(key.location());
    }

    /** Todo registro do port aceita referências criadas pelo objeto, então não há o que ligar. */
    public RegistryBuilder<T> withIntrusiveHolders() {
        return this;
    }

    public RegistryBuilder<T> maxId(int maxId) {
        this.maxId = maxId;
        return this;
    }

    /** Pede que o cliente use os mesmos números do servidor. */
    public RegistryBuilder<T> sync(boolean sync) {
        this.sync = sync;
        return this;
    }

    public RegistryBuilder<T> onAdd(AddCallback<T> callback) {
        onAdd.add(callback);
        return this;
    }

    public RegistryBuilder<T> onBake(BakeCallback<T> callback) {
        onBake.add(callback);
        return this;
    }

    /** Cria o registro, sem torná-lo encontrável pela chave. */
    public Registry<T> create() {
        return new Built<>(this);
    }

    static final class Built<T> extends MappedRegistry<T> {

        private final List<AddCallback<T>> onAdd;
        private final List<BakeCallback<T>> onBake;
        private final ResourceLocation defaultKey;
        private final int maxId;
        private final boolean sync;

        private Built(RegistryBuilder<T> builder) {
            super(builder.key);
            onAdd = List.copyOf(builder.onAdd);
            onBake = List.copyOf(builder.onBake);
            defaultKey = builder.defaultKey;
            maxId = builder.maxId;
            sync = builder.sync;
        }

        @Override
        public synchronized void add(ResourceLocation name, T value) {
            if (size() > maxId) throw new IllegalStateException(
                "O registro " + key().location() + " está cheio e não aceita " + name);
            super.add(name, value);
            for (AddCallback<T> callback : onAdd)
                callback.onAdd(this, getId(value), ResourceKey.create(key(), name), value);
        }

        @Override
        public T get(ResourceLocation name) {
            T value = super.get(name);
            return value == null && defaultKey != null ? super.get(defaultKey) : value;
        }

        @Override
        public ResourceLocation getKey(T value) {
            ResourceLocation name = super.getKey(value);
            return name == null ? defaultKey : name;
        }

        @Override
        public T byId(int id) {
            T value = super.byId(id);
            return value == null && defaultKey != null ? super.get(defaultKey) : value;
        }

        boolean isSynced() {
            return sync;
        }

        void bake() {
            for (BakeCallback<T> callback : onBake) callback.onBake(this);
        }
    }
}
