package com.akashic.modern.neoforge.attachment;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.neoforge.registries.NeoForgeRegistries;

/** Guarda os dados de um objeto. */
public class AttachmentHolder implements IAttachmentHolder {

    /** Onde os dados ficam no NBT do dono, como no NeoForge. */
    public static final String ATTACHMENTS_NBT_KEY = "neoforge:attachments";

    private static final Logger LOGGER = LogManager.getLogger("Create/Attachments");

    private Map<AttachmentType<?>, Object> attachments;

    /** O objeto que os dados veem como dono. */
    protected IAttachmentHolder exposedHolder() {
        return this;
    }

    @Override
    public final boolean hasAttachments() {
        return attachments != null && !attachments.isEmpty();
    }

    @Override
    public final boolean hasData(AttachmentType<?> type) {
        return attachments != null && attachments.containsKey(Objects.requireNonNull(type));
    }

    @Override
    @SuppressWarnings("unchecked")
    public final <T> T getData(AttachmentType<T> type) {
        T value = attachments == null ? null : (T) attachments.get(Objects.requireNonNull(type));
        if (value == null) {
            value = Objects.requireNonNull(type.defaultValue.apply(exposedHolder()));
            setData(type, value);
        }
        return value;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T setData(AttachmentType<T> type, T data) {
        Objects.requireNonNull(data);
        if (NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type) == null)
            throw new IllegalArgumentException("Tipo de dado que não foi registrado");
        if (attachments == null) attachments = new IdentityHashMap<>(4);
        return (T) attachments.put(type, data);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T removeData(AttachmentType<T> type) {
        return attachments == null ? null : (T) attachments.remove(Objects.requireNonNull(type));
    }

    /** @return {@code null} se não há nada a gravar */
    @SuppressWarnings("unchecked")
    public final NBTTagCompound serializeAttachments(HolderLookup.Provider provider) {
        if (attachments == null) return null;
        NBTTagCompound tag = null;
        for (Map.Entry<AttachmentType<?>, Object> e : attachments.entrySet()) {
            var serializer = (IAttachmentSerializer<?, Object>) e.getKey().serializer;
            if (serializer == null) continue;
            NBTBase value = serializer.write(e.getValue(), provider);
            if (value == null) continue;
            if (tag == null) tag = new NBTTagCompound();
            tag.setTag(
                NeoForgeRegistries.ATTACHMENT_TYPES.getKey(e.getKey())
                    .toString(),
                value);
        }
        return tag;
    }

    @SuppressWarnings("unchecked")
    public final void deserializeAttachments(HolderLookup.Provider provider, NBTTagCompound tag) {
        for (Object key : tag.func_150296_c()) {
            String name = (String) key;
            AttachmentType<Object> type = (AttachmentType<Object>) NeoForgeRegistries.ATTACHMENT_TYPES
                .get(new ResourceLocation(name));
            if (type == null || type.serializer == null) {
                LOGGER.error("Dado desconhecido ou que não pode ser lido, ignorado: {}", name);
                continue;
            }
            try {
                Object value = ((IAttachmentSerializer<NBTBase, Object>) type.serializer)
                    .read(exposedHolder(), tag.getTag(name), provider);
                if (value != null) setData(type, value);
            } catch (RuntimeException e) {
                LOGGER.error("Não foi possível ler o dado {}: {}", name, e.toString());
            }
        }
    }

    /** Copia para o jogador que renasceu os dados que sobrevivem à morte. */
    @SuppressWarnings("unchecked")
    final void copyTo(AttachmentHolder to, HolderLookup.Provider provider, boolean death) {
        if (attachments == null) return;
        for (Map.Entry<AttachmentType<?>, Object> e : attachments.entrySet()) {
            AttachmentType<Object> type = (AttachmentType<Object>) e.getKey();
            if (type.serializer == null || death && !type.copyOnDeath) continue;
            Object copy;
            if (type.copyHandler != null) {
                copy = type.copyHandler.copy(e.getValue(), to.exposedHolder(), provider);
            } else {
                var serializer = (IAttachmentSerializer<NBTBase, Object>) type.serializer;
                NBTBase tag = serializer.write(e.getValue(), provider);
                copy = tag == null ? null : serializer.read(to.exposedHolder(), tag, provider);
            }
            if (copy != null) to.setData(type, copy);
        }
    }
}
