package com.tterrag.registrate.builders;

import java.util.function.Supplier;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.akashic.modern.client.color.item.ItemColor;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.world.item.BurnTimes;
import com.akashic.modern.world.item.ItemProperties;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import cpw.mods.fml.common.FMLCommonHandler;

public class ItemBuilder<T extends Item, P> extends AbstractBuilder<Item, T, P, ItemBuilder<T, P>> {

    private final NonNullFunction<ItemProperties, T> factory;
    private NonNullSupplier<ItemProperties> initialProperties = ItemProperties::new;
    private NonNullFunction<ItemProperties, ItemProperties> propertiesCallback = p -> p;

    protected ItemBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        NonNullFunction<ItemProperties, T> factory) {
        super(owner, parent, name, callback, Registries.ITEM);
        this.factory = factory;
    }

    public static <T extends Item, P> ItemBuilder<T, P> create(AbstractRegistrate<?> owner, P parent, String name,
        BuilderCallback callback, NonNullFunction<ItemProperties, T> factory) {
        return new ItemBuilder<>(owner, parent, name, callback, factory);
    }

    public ItemBuilder<T, P> properties(NonNullUnaryOperator<ItemProperties> func) {
        propertiesCallback = propertiesCallback.andThen(func);
        return this;
    }

    public ItemBuilder<T, P> initialProperties(NonNullSupplier<ItemProperties> properties) {
        initialProperties = properties;
        return this;
    }

    public ItemBuilder<T, P> tab(CreativeTabs tab) {
        return onRegister(item -> item.setCreativeTab(tab));
    }

    /** Cor das faces com "tintindex". */
    public ItemBuilder<T, P> color(NonNullSupplier<Supplier<ItemColor>> color) {
        // A cor só existe no cliente.
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(item -> ClientItemProperties.setColor(item, color));
        return this;
    }

    /** Desenho, pose e o que mais o cliente faz de diferente com o item. */
    public ItemBuilder<T, P> clientExtension(NonNullSupplier<Supplier<IClientItemExtensions>> extension) {
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(item -> ClientItemProperties.setExtension(item, extension));
        return this;
    }

    /** Tempo de queima na fornalha, em ticks. */
    public ItemBuilder<T, P> burnTime(int ticks) {
        return onRegister(item -> BurnTimes.set(item, ticks));
    }

    @Override
    protected T createEntry() {
        return factory.apply(propertiesCallback.apply(initialProperties.get()));
    }

    @Override
    protected RegistryEntry<Item, T> createEntryWrapper(DeferredHolder<Item, T> delegate) {
        return new ItemEntry<>(getOwner(), delegate.getKey());
    }

    @Override
    public ItemEntry<T> register() {
        return (ItemEntry<T>) super.register();
    }
}
