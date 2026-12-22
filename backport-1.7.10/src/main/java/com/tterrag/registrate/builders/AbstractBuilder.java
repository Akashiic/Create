package com.tterrag.registrate.builders;

import com.akashic.modern.core.Registry;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;

public abstract class AbstractBuilder<R, T extends R, P, S extends AbstractBuilder<R, T, P, S>>
    implements Builder<R, T, P, S> {

    private final AbstractRegistrate<?> owner;
    private final P parent;
    private final String name;
    private final BuilderCallback callback;
    private final ResourceKey<? extends Registry<R>> registryKey;

    protected AbstractBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        ResourceKey<? extends Registry<R>> registryKey) {
        this.owner = owner;
        this.parent = parent;
        this.name = name;
        this.callback = callback;
        this.registryKey = registryKey;
    }

    protected abstract T createEntry();

    @Override
    public RegistryEntry<R, T> register() {
        return callback.accept(name, registryKey, this, this::createEntry, this::createEntryWrapper);
    }

    protected RegistryEntry<R, T> createEntryWrapper(DeferredHolder<R, T> delegate) {
        return new RegistryEntry<>(owner, delegate.getKey());
    }

    @Override
    public AbstractRegistrate<?> getOwner() {
        return owner;
    }

    @Override
    public P getParent() {
        return parent;
    }

    @Override
    public String getName() {
        return name;
    }

    public BuilderCallback getCallback() {
        return callback;
    }

    @Override
    public ResourceKey<? extends Registry<R>> getRegistryKey() {
        return registryKey;
    }

    @SafeVarargs
    public final S tag(TagKey<R>... tags) {
        return onRegister(entry -> { for (TagKey<R> tag : tags) applyTag(tag, entry); });
    }

    @SafeVarargs
    public final S removeTag(TagKey<R>... tags) {
        return onRegister(entry -> { for (TagKey<R> tag : tags) applyTagRemoval(tag, entry); });
    }

    protected void applyTag(TagKey<R> tag, T entry) {
        TagManager.add(tag, entry);
    }

    protected void applyTagRemoval(TagKey<R> tag, T entry) {
        TagManager.remove(tag, entry);
    }

    /** Os textos vêm do jar oficial. */
    public S lang(String name) {
        return self();
    }
}
