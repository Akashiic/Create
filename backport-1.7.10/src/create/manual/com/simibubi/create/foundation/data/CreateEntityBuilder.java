package com.simibubi.create.foundation.data;

import net.minecraft.entity.Entity;

import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.MobCategory;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.builders.EntityBuilder;

/** Sem o Flywheel, a entidade é sempre desenhada pelo renderizador comum dela. */
public class CreateEntityBuilder<T extends Entity, P> extends EntityBuilder<T, P> {

    public static <T extends Entity, P> EntityBuilder<T, P> create(AbstractRegistrate<?> owner, P parent, String name,
        BuilderCallback callback, EntityType.EntityFactory<T> factory, MobCategory classification) {
        return new CreateEntityBuilder<>(owner, parent, name, callback, factory, classification);
    }

    public CreateEntityBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        EntityType.EntityFactory<T> factory, MobCategory classification) {
        super(owner, parent, name, callback, factory, classification);
    }
}
