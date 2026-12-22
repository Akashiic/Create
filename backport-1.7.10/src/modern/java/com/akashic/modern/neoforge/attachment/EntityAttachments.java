package com.akashic.modern.neoforge.attachment;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

import com.akashic.modern.core.RegistryAccess;

/**
 * Dados de uma entidade. Ficam nas propriedades estendidas do Forge 1.7.10, que já são gravadas e lidas junto com ela.
 */
public final class EntityAttachments extends AttachmentHolder implements IExtendedEntityProperties {

    private final Entity entity;

    private EntityAttachments(Entity entity) {
        this.entity = entity;
    }

    /**
     * Prepara uma entidade. Chamado no construtor de todas, porque o Forge só lê do arquivo as propriedades que já
     * existem quando a entidade carrega.
     */
    public static void attach(Entity entity) {
        if (entity.getExtendedProperties(ATTACHMENTS_NBT_KEY) == null)
            entity.registerExtendedProperties(ATTACHMENTS_NBT_KEY, new EntityAttachments(entity));
    }

    public static EntityAttachments of(Entity entity) {
        attach(entity);
        return (EntityAttachments) entity.getExtendedProperties(ATTACHMENTS_NBT_KEY);
    }

    /** @param death {@code false} quando o jogador só voltou do End, e então tudo é copiado */
    public static void copy(Entity from, Entity to, boolean death) {
        of(from).copyTo(of(to), RegistryAccess.GLOBAL, death);
    }

    @Override
    protected IAttachmentHolder exposedHolder() {
        return entity;
    }

    @Override
    public void init(Entity entity, World world) {}

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        NBTTagCompound saved = serializeAttachments(RegistryAccess.GLOBAL);
        if (saved != null) tag.setTag(ATTACHMENTS_NBT_KEY, saved);
        else tag.removeTag(ATTACHMENTS_NBT_KEY);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        if (tag.hasKey(ATTACHMENTS_NBT_KEY, 10))
            deserializeAttachments(RegistryAccess.GLOBAL, tag.getCompoundTag(ATTACHMENTS_NBT_KEY));
    }
}
