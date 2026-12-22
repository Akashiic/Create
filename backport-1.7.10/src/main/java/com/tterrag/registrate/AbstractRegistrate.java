package com.tterrag.registrate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.screens.inventory.MenuAccess;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.fluids.BaseFlowingFluid;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.neoforge.registries.RegisterEvent;
import com.akashic.modern.neoforge.registries.Registrar;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.MobCategory;
import com.akashic.modern.world.item.CreativeModeTab;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.level.block.ModernBlock;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.BlockEntityBuilder;
import com.tterrag.registrate.builders.BlockEntityBuilder.BlockEntityFactory;
import com.tterrag.registrate.builders.Builder;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.builders.EntityBuilder;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.builders.MenuBuilder;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/**
 * Declara e registra os objetos de um mod. Tem a interface da biblioteca Registrate, que o Create usa, reescrita para
 * o 1.7.10 e sem a geração de dados, que o jar oficial já traz pronta.
 */
public abstract class AbstractRegistrate<S extends AbstractRegistrate<S>> {

    private static final List<AbstractRegistrate<?>> INSTANCES = new ArrayList<>();

    /** Todos os registradores criados até agora, para registrar o que cada um declarou. */
    public static List<AbstractRegistrate<?>> instances() {
        return List.copyOf(INSTANCES);
    }

    private static final class Registration<R, T extends R> {

        final NonNullSupplier<? extends T> creator;
        final RegistryEntry<R, T> entry;
        final List<NonNullConsumer<?>> callbacks = new ArrayList<>();

        Registration(NonNullSupplier<? extends T> creator, RegistryEntry<R, T> entry) {
            this.creator = creator;
            this.entry = entry;
        }
    }

    private final String modid;
    /** Se os eventos de registro do mod já chamam esta declaração. */
    private boolean listening;
    private final Map<ResourceKey<?>, Map<String, Registration<?, ?>>> registrations = new LinkedHashMap<>();
    /** Chamadas de objetos que ainda não terminaram de ser declarados; a declaração as leva consigo. */
    private final Map<ResourceKey<?>, Map<String, List<NonNullConsumer<?>>>> callbacks = new LinkedHashMap<>();
    private final Map<ResourceKey<?>, List<Runnable>> afterRegistry = new LinkedHashMap<>();
    private final Set<ResourceKey<?>> finished = new HashSet<>();

    protected AbstractRegistrate(String modid) {
        this.modid = modid;
        INSTANCES.add(this);
    }

    @SuppressWarnings("unchecked")
    protected final S self() {
        return (S) this;
    }

    public String getModid() {
        return modid;
    }

    // Declaração

    protected <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
        Builder<R, T, ?, ?> builder, NonNullSupplier<? extends T> creator,
        NonNullFunction<DeferredHolder<R, T>, ? extends RegistryEntry<R, T>> entryFactory) {
        if (finished.contains(type))
            throw new IllegalStateException(modid + ":" + name + " declarado depois do registro de " + type.location());
        RegistryEntry<R, T> entry = entryFactory
            .apply(DeferredHolder.create(type, new ResourceLocation(modid, name)));
        // Declarar de novo troca a declaração anterior; o Create faz isso com o item de uma das janelas.
        // As chamadas pedidas para a primeira declaração vão embora com ela.
        Registration<R, T> registration = new Registration<>(creator, entry);
        Map<String, List<NonNullConsumer<?>>> pending = callbacks.get(type);
        List<NonNullConsumer<?>> own = pending == null ? null : pending.remove(name);
        if (own != null) registration.callbacks.addAll(own);
        registrations.computeIfAbsent(type, k -> new LinkedHashMap<>())
            .put(name, registration);
        return entry;
    }

    public <R, T extends R, P, S2 extends Builder<R, T, P, S2>> S2 entry(String name,
        NonNullFunction<BuilderCallback, S2> factory) {
        return factory.apply(this::accept);
    }

    @SuppressWarnings("unchecked")
    public <R, T extends R> RegistryEntry<R, T> get(String name, ResourceKey<? extends Registry<R>> type) {
        Registration<?, ?> registration = registrations.getOrDefault(type, Map.of())
            .get(name);
        if (registration == null)
            throw new IllegalArgumentException("Não existe " + modid + ":" + name + " em " + type.location());
        return (RegistryEntry<R, T>) registration.entry;
    }

    @SuppressWarnings("unchecked")
    public <R> Collection<RegistryEntry<R, R>> getAll(ResourceKey<? extends Registry<R>> type) {
        List<RegistryEntry<R, R>> all = new ArrayList<>();
        for (Registration<?, ?> r : registrations.getOrDefault(type, Map.of())
            .values()) all.add((RegistryEntry<R, R>) r.entry);
        return all;
    }

    public <R, T extends R> void addRegisterCallback(String name, ResourceKey<? extends Registry<R>> type,
        NonNullConsumer<? super T> callback) {
        Registration<?, ?> declared = registrations.getOrDefault(type, Map.of())
            .get(name);
        if (declared != null) declared.callbacks.add(callback);
        else callbacks.computeIfAbsent(type, k -> new LinkedHashMap<>())
            .computeIfAbsent(name, k -> new ArrayList<>())
            .add(callback);
    }

    /** Chama {@code callback} quando todo o registro {@code type} estiver pronto. */
    public <R> void addRegisterCallback(ResourceKey<? extends Registry<R>> type, Runnable callback) {
        if (finished.contains(type)) callback.run();
        else afterRegistry.computeIfAbsent(type, k -> new ArrayList<>())
            .add(callback);
    }

    public <R> boolean isRegistered(ResourceKey<? extends Registry<R>> type) {
        return finished.contains(type);
    }

    public <T extends Block> BlockBuilder<T, S> block(String name, NonNullFunction<ModernBlock.Properties, T> factory) {
        return block(self(), name, factory);
    }

    public <T extends Block, P> BlockBuilder<T, P> block(P parent, String name,
        NonNullFunction<ModernBlock.Properties, T> factory) {
        return entry(name, callback -> BlockBuilder.create(this, parent, name, callback, factory));
    }

    public <T extends Item> ItemBuilder<T, S> item(String name, NonNullFunction<ItemProperties, T> factory) {
        return item(self(), name, factory);
    }

    public <T extends Item, P> ItemBuilder<T, P> item(P parent, String name,
        NonNullFunction<ItemProperties, T> factory) {
        return entry(name, callback -> ItemBuilder.create(this, parent, name, callback, factory));
    }

    public <T extends TileEntity> BlockEntityBuilder<T, S> blockEntity(String name, BlockEntityFactory<T> factory) {
        return blockEntity(self(), name, factory);
    }

    public <T extends TileEntity, P> BlockEntityBuilder<T, P> blockEntity(P parent, String name,
        BlockEntityFactory<T> factory) {
        return entry(name, callback -> BlockEntityBuilder.create(this, parent, name, callback, factory));
    }

    public FluidBuilder<BaseFlowingFluid.Flowing, S> fluid(String name, ResourceLocation stillTexture,
        ResourceLocation flowingTexture) {
        return entry(
            name,
            callback -> FluidBuilder.create(this, self(), name, callback, stillTexture, flowingTexture));
    }

    public FluidBuilder<BaseFlowingFluid.Flowing, S> fluid(String name, ResourceLocation stillTexture,
        ResourceLocation flowingTexture, FluidBuilder.FluidTypeFactory typeFactory) {
        return entry(
            name,
            callback -> FluidBuilder.create(this, self(), name, callback, stillTexture, flowingTexture, typeFactory));
    }

    public <T extends Entity> EntityBuilder<T, S> entity(String name, EntityType.EntityFactory<T> factory,
        MobCategory classification) {
        return entity(self(), name, factory, classification);
    }

    public <T extends Entity, P> EntityBuilder<T, P> entity(P parent, String name, EntityType.EntityFactory<T> factory,
        MobCategory classification) {
        return entry(name, callback -> EntityBuilder.create(this, parent, name, callback, factory, classification));
    }

    public <T extends Container, SC extends GuiScreen & MenuAccess<T>> MenuBuilder<T, SC, S> menu(String name,
        MenuBuilder.ForgeMenuFactory<T> factory, NonNullSupplier<MenuBuilder.ScreenFactory<T, SC>> screenFactory) {
        return entry(name, callback -> new MenuBuilder<>(this, self(), name, callback, factory, screenFactory));
    }

    /** Aba em que os itens declarados a seguir entram sozinhos. O Create monta as abas dele por conta própria. */
    public S defaultCreativeTab(ResourceKey<CreativeModeTab> tab) {
        if (tab != null) throw new UnsupportedOperationException("Ponha o item na aba pelo gerador dela: " + tab);
        return self();
    }

    // Registro

    /** Registra cada tipo de objeto quando chegar a vez dele no carregamento. */
    public S registerEventListeners(IEventBus bus) {
        listening = true;
        bus.addListener(RegisterEvent.class, event -> registerEntries(event.getRegistryKey()));
        bus.addListener(EventPriority.LOWEST, RegisterEvent.class, event -> finish(event.getRegistryKey()));
        return self();
    }

    /** Cria e registra tudo o que foi declarado, se ninguém ligou os eventos. Chame uma vez, no preInit do mod. */
    public void registerAll() {
        if (listening) return;
        // Blocos líquidos precisam dos fluidos; itens e entidades de bloco precisam dos blocos.
        Set<ResourceKey<?>> order = new java.util.LinkedHashSet<>(
            List.of(Registries.FLUID, Registries.BLOCK, Registries.ITEM, Registries.BLOCK_ENTITY_TYPE));
        order.addAll(registrations.keySet());
        order.addAll(afterRegistry.keySet());
        for (ResourceKey<?> type : order) {
            registerEntries(type);
            finish(type);
        }
    }

    private void registerEntries(ResourceKey<?> type) {
        for (Registration<?, ?> r : registrations.getOrDefault(type, Map.of())
            .values()) register(type, r);
        finished.add(type);
    }

    /** Chamado quando todos os mods já registraram os objetos deste tipo. */
    private void finish(ResourceKey<?> type) {
        Map<String, List<NonNullConsumer<?>>> unused = callbacks.remove(type);
        if (unused != null && !unused.isEmpty())
            throw new IllegalStateException("Declarações sem register() em " + type.location() + ": " + unused.keySet());
        List<Runnable> after = afterRegistry.remove(type);
        if (after != null) after.forEach(Runnable::run);
    }

    @SuppressWarnings("unchecked")
    private <R, T extends R> void register(ResourceKey<?> type, Registration<R, T> r) {
        T value = r.creator.get();
        Registrar.register((ResourceKey<? extends Registry<R>>) type, r.entry.getId(), value);
        r.entry.bind(value);
        for (NonNullConsumer<?> c : r.callbacks) ((NonNullConsumer<T>) c).accept(value);
    }
}
