package com.akashic.modern.neoforge.registries;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;

import cpw.mods.fml.common.registry.GameRegistry;

/** Põe objetos nos registros, inclusive nos que pertencem ao FML. */
public final class Registrar {

    private static final Map<ResourceKey<?>, Registry<?>> OWN = new HashMap<>();

    static {
        add(BuiltInRegistries.BLOCK_ENTITY_TYPE);
    }

    private Registrar() {}

    /** Torna um registro do port acessível pela chave dele. */
    public static void add(Registry<?> registry) {
        OWN.put(registry.key(), registry);
    }

    /** Blocos e itens só podem ser registrados pelo mod cujo id é o domínio do nome, durante o preInit dele. */
    @SuppressWarnings("unchecked")
    public static <R> void register(ResourceKey<? extends Registry<R>> type, ResourceLocation name, R value) {
        String path = name.getResourcePath();
        ResourceKey<?> key = type;
        if (key == Registries.BLOCK) {
            Block block = (Block) value;
            block.setBlockName(descriptionId("block", name));
            GameRegistry.registerBlock(block, null, path);
        } else if (key == Registries.ITEM) {
            Item item = (Item) value;
            item.setUnlocalizedName(descriptionId("item", name));
            GameRegistry.registerItem(item, path);
        } else {
            Registry<R> registry = (Registry<R>) OWN.get(type);
            if (registry == null) throw new IllegalArgumentException("Registro desconhecido: " + type.location());
            registry.add(name, value);
        }
    }

    private static String descriptionId(String kind, ResourceLocation name) {
        return kind + "." + name.getResourceDomain()
            + "."
            + name.getResourcePath()
                .replace('/', '.');
    }
}
