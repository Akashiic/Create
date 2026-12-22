package com.akashic.modern.network.syncher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.akashic.modern.network.RegistryFriendlyByteBuf;

/**
 * Valores que o servidor mantém iguais em quem vê a entidade. É separado do {@code DataWatcher} do 1.7.10, que só
 * aceita alguns tipos e 32 valores.
 */
public final class SynchedEntityData {

    private static final Map<Class<?>, Integer> LAST_ID = new HashMap<>();
    private static final int END = 255;

    private final SyncedDataHolder holder;
    private final Item<?>[] items;
    private boolean dirty;

    private SynchedEntityData(SyncedDataHolder holder, Item<?>[] items) {
        this.holder = holder;
        this.items = items;
    }

    /** Reserva um número para um valor novo. Chame ao inicializar a classe da entidade. */
    public static synchronized <T> EntityDataAccessor<T> defineId(Class<? extends SyncedDataHolder> owner,
        EntityDataSerializer<T> serializer) {
        int id = 0;
        for (Class<?> c = owner; c != null; c = c.getSuperclass()) {
            Integer last = LAST_ID.get(c);
            if (last == null) continue;
            id = last + 1;
            break;
        }
        if (id >= END) throw new IllegalStateException("Valores sincronizados demais em " + owner.getName());
        LAST_ID.put(owner, id);
        return serializer.createAccessor(id);
    }

    @SuppressWarnings("unchecked")
    private <T> Item<T> item(EntityDataAccessor<T> key) {
        return (Item<T>) items[key.id()];
    }

    public <T> T get(EntityDataAccessor<T> key) {
        return item(key).value;
    }

    public <T> void set(EntityDataAccessor<T> key, T value) {
        set(key, value, false);
    }

    /** @param force manda mesmo que o valor seja igual ao que já estava */
    public <T> void set(EntityDataAccessor<T> key, T value, boolean force) {
        Item<T> item = item(key);
        if (!force && Objects.equals(value, item.value)) return;
        item.value = value;
        holder.onSyncedDataUpdated(key);
        item.dirty = true;
        dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    /** @return os valores mudados desde a última vez, ou {@code null} se nenhum mudou */
    public List<DataValue<?>> packDirty() {
        if (!dirty) return null;
        dirty = false;
        List<DataValue<?>> changed = new ArrayList<>();
        for (Item<?> item : items) if (item.dirty) {
            item.dirty = false;
            changed.add(item.pack());
        }
        return changed;
    }

    /** @return os valores diferentes do inicial, ou {@code null} se são todos iniciais */
    public List<DataValue<?>> getNonDefaultValues() {
        List<DataValue<?>> changed = new ArrayList<>();
        for (Item<?> item : items) if (!Objects.equals(item.value, item.initial)) changed.add(item.pack());
        return changed.isEmpty() ? null : changed;
    }

    public void assignValues(List<DataValue<?>> values) {
        for (DataValue<?> v : values) assign(v);
        holder.onSyncedDataUpdated(values);
    }

    @SuppressWarnings("unchecked")
    private <T> void assign(DataValue<T> value) {
        Item<T> item = (Item<T>) items[value.key.id()];
        item.value = value.value;
        holder.onSyncedDataUpdated(item.key);
    }

    /** Grava uma lista de valores; {@code null} vale por vazia. */
    public static void write(RegistryFriendlyByteBuf buffer, List<DataValue<?>> values) {
        if (values != null) for (DataValue<?> v : values) v.write(buffer);
        buffer.writeByte(END);
    }

    public List<DataValue<?>> read(RegistryFriendlyByteBuf buffer) {
        List<DataValue<?>> values = new ArrayList<>();
        for (int id; (id = buffer.readUnsignedByte()) != END;) values.add(items[id].read(buffer));
        return values;
    }

    /** Um valor pronto para ir pela rede. */
    public record DataValue<T>(EntityDataAccessor<T> key, T value) {

        public int id() {
            return key.id();
        }

        void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeByte(key.id());
            key.serializer()
                .codec()
                .encode(buffer, value);
        }
    }

    private static final class Item<T> {

        final EntityDataAccessor<T> key;
        final T initial;
        T value;
        boolean dirty;

        Item(EntityDataAccessor<T> key, T initial) {
            this.key = key;
            this.initial = initial;
            this.value = initial;
        }

        DataValue<T> pack() {
            return new DataValue<>(
                key,
                key.serializer()
                    .copy(value));
        }

        DataValue<T> read(RegistryFriendlyByteBuf buffer) {
            return new DataValue<>(
                key,
                key.serializer()
                    .codec()
                    .decode(buffer));
        }
    }

    public static final class Builder {

        private final SyncedDataHolder holder;
        private final Item<?>[] items;

        public Builder(SyncedDataHolder holder) {
            this.holder = holder;
            Integer last = null;
            for (Class<?> c = holder.getClass(); c != null && last == null; c = c.getSuperclass()) last = LAST_ID.get(c);
            items = new Item<?>[last == null ? 0 : last + 1];
        }

        public <T> Builder define(EntityDataAccessor<T> key, T initial) {
            if (items[key.id()] != null) throw new IllegalStateException("Valor definido duas vezes: " + key.id());
            items[key.id()] = new Item<>(key, initial);
            return this;
        }

        public SynchedEntityData build() {
            for (int i = 0; i < items.length; i++) if (items[i] == null)
                throw new IllegalStateException(holder.getClass() + " não definiu o valor sincronizado " + i);
            return new SynchedEntityData(holder, items);
        }
    }
}
