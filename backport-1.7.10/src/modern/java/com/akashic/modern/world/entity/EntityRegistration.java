package com.akashic.modern.world.entity;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.registry.EntityRegistry;

/** Liga os tipos do port ao FML, que cuida de rastrear a entidade e de criar a cópia dela no cliente. */
final class EntityRegistration {

    private static final Map<String, Integer> NEXT_ID = new HashMap<>();

    private EntityRegistration() {}

    @SuppressWarnings("unchecked")
    static void register(ResourceLocation name, EntityType<?> type) {
        ModContainer mod = Loader.instance()
            .getIndexedModList()
            .get(name.getResourceDomain());
        if (mod == null) throw new IllegalStateException("Nenhum mod para a entidade " + name);
        Class<? extends Entity> entityClass = type.getBaseClass();
        // Com o nome já aqui, o FML não inventa "create.nome", e o que vai para o disco é o nome moderno.
        if (type.canSerialize()) {
            EntityList.classToStringMapping.put(entityClass, name.toString());
            EntityList.stringToClassMapping.put(name.toString(), entityClass);
        }
        EntityRegistry.registerModEntity(
            entityClass,
            name.getResourcePath(),
            NEXT_ID.merge(mod.getModId(), 1, Integer::sum),
            mod.getMod(),
            type.clientTrackingRange() * 16,
            type.updateInterval(),
            type.trackDeltas());
        EntityRegistry.instance()
            .lookupModSpawn(entityClass, false)
            .setCustomSpawning(message -> ClientEntitySpawner.create(type), false);
    }

    /** Fica separada para o servidor nunca carregar classes do cliente. */
    private static final class ClientEntitySpawner {

        /** O número, a posição e o resto chegam depois, nos dados extras da mensagem. */
        static Entity create(EntityType<?> type) {
            return type.create(
                cpw.mods.fml.client.FMLClientHandler.instance()
                    .getWorldClient());
        }
    }
}
