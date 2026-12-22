package com.akashic.modern.tags;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.entity.EntityType;

public final class EntityTypeTags {

    public static final TagKey<EntityType<?>> ARTHROPOD = tag("arthropod");

    private EntityTypeTags() {}

    private static TagKey<EntityType<?>> tag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(name));
    }
}
