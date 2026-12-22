package com.akashic.modern.world.level.saveddata;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;

/** Os {@link SavedData} de uma dimensão, gravados com os dados por mundo do 1.7.10. */
public final class DimensionDataStorage {

    private static final Map<WorldServer, DimensionDataStorage> ALL = new WeakHashMap<>();

    private final MapStorage storage;

    private DimensionDataStorage(MapStorage storage) {
        this.storage = storage;
    }

    public static DimensionDataStorage of(WorldServer level) {
        return ALL.computeIfAbsent(level, l -> new DimensionDataStorage(l.perWorldStorage));
    }

    /** @return {@code null} se nada foi gravado com esse nome */
    @SuppressWarnings("unchecked")
    public <T extends SavedData> T get(SavedData.Factory<T> factory, String name) {
        Envelope envelope = (Envelope) storage.loadData(Envelope.class, name);
        if (envelope == null) return null;
        if (envelope.data == null) {
            envelope.data = factory.deserializer()
                .apply(envelope.read);
            envelope.read = null;
        }
        return (T) envelope.data;
    }

    public <T extends SavedData> T computeIfAbsent(SavedData.Factory<T> factory, String name) {
        T data = get(factory, name);
        if (data != null) return data;
        data = factory.constructor()
            .get();
        set(name, data);
        return data;
    }

    public void set(String name, SavedData data) {
        Envelope envelope = new Envelope(name);
        envelope.data = data;
        storage.setData(name, envelope);
    }

    /** O 1.7.10 cria este objeto pelo construtor que recebe o nome e só depois lê o arquivo. */
    public static final class Envelope extends WorldSavedData {

        private SavedData data;
        private NBTTagCompound read;

        public Envelope(String name) {
            super(name);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            read = tag;
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            NBTTagCompound saved = data != null ? data.save(new NBTTagCompound()) : read;
            for (String key : saved.getAllKeys()) tag.setTag(key, saved.getTag(key));
        }

        @Override
        public boolean isDirty() {
            return data != null && data.isDirty();
        }

        @Override
        public void setDirty(boolean dirty) {
            if (data != null) data.setDirty(dirty);
        }
    }
}
