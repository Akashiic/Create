package com.tterrag.registrate.builders;

import net.minecraft.entity.Entity;

import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.EntityRendererProvider;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.MobCategory;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.EntityEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import cpw.mods.fml.common.FMLCommonHandler;

public class EntityBuilder<T extends Entity, P>
    extends AbstractBuilder<EntityType<?>, EntityType<T>, P, EntityBuilder<T, P>> {

    private final EntityType.EntityFactory<T> factory;
    private final MobCategory classification;
    private NonNullConsumer<EntityType.Builder<T>> properties = b -> {};

    protected EntityBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        EntityType.EntityFactory<T> factory, MobCategory classification) {
        super(owner, parent, name, callback, Registries.ENTITY_TYPE);
        this.factory = factory;
        this.classification = classification;
    }

    public static <T extends Entity, P> EntityBuilder<T, P> create(AbstractRegistrate<?> owner, P parent, String name,
        BuilderCallback callback, EntityType.EntityFactory<T> factory, MobCategory classification) {
        return new EntityBuilder<>(owner, parent, name, callback, factory, classification);
    }

    public EntityBuilder<T, P> properties(NonNullConsumer<EntityType.Builder<T>> func) {
        NonNullConsumer<EntityType.Builder<T>> before = properties;
        properties = b -> {
            before.accept(b);
            func.accept(b);
        };
        return this;
    }

    public EntityBuilder<T, P> renderer(
        NonNullSupplier<NonNullFunction<EntityRendererProvider.Context, EntityRenderer<? super T>>> renderer) {
        // As classes de renderizador só existem no cliente.
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(type -> ClientEntityProperties.setRenderer(type, renderer));
        return this;
    }

    @Override
    protected EntityType<T> createEntry() {
        EntityType.Builder<T> builder = EntityType.Builder.of(factory, classification);
        properties.accept(builder);
        return builder.build(getName());
    }

    @Override
    protected RegistryEntry<EntityType<?>, EntityType<T>> createEntryWrapper(
        DeferredHolder<EntityType<?>, EntityType<T>> delegate) {
        return new EntityEntry<>(getOwner(), delegate.getKey());
    }

    @Override
    public EntityEntry<T> register() {
        return (EntityEntry<T>) super.register();
    }
}
