package com.tterrag.registrate.util.entry;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.entity.EntityType;
import com.tterrag.registrate.AbstractRegistrate;

public class EntityEntry<T extends Entity> extends RegistryEntry<EntityType<?>, EntityType<T>> {

    public EntityEntry(AbstractRegistrate<?> owner, ResourceKey<EntityType<?>> key) {
        super(owner, key);
    }

    public T create(World level) {
        return get().create(level);
    }

    public boolean is(Entity entity) {
        return entity != null && EntityType.of(entity) == get();
    }
}
