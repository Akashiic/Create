package com.akashic.modern.core.registries;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.item.Item;
import net.minecraft.util.RegistryNamespaced;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.RegistryAliases;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.effect.MobEffectRegistry;
import com.akashic.modern.world.entity.ai.attributes.AttributeRegistry;
import com.akashic.modern.world.item.alchemy.Potion;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.material.FlowingTwin;
import com.akashic.modern.core.component.DataComponentType;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/** Os registros do jogo. */
public final class BuiltInRegistries {

    public static final Registry<Block> BLOCK = new Legacy<>(Registries.BLOCK, Block.blockRegistry);
    public static final Registry<Item> ITEM = new Legacy<>(Registries.ITEM, Item.itemRegistry);
    public static final Registry<Fluid> FLUID = new Fluids();
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = new MappedRegistry<>(
        Registries.BLOCK_ENTITY_TYPE);

    public static final Registry<DataComponentType<?>> DATA_COMPONENT_TYPE = new MappedRegistry<>(
        Registries.DATA_COMPONENT_TYPE) {

        @Override
        public synchronized void add(ResourceLocation name, DataComponentType<?> value) {
            super.add(name, value);
            value.setName(name);
        }
    };

    public static final Registry<Potion> POTION = new MappedRegistry<>(Registries.POTION);

    private static final Map<ResourceLocation, Registry<?>> ALL = new ConcurrentHashMap<>();

    static {
        for (Registry<?> r : List.of(BLOCK, ITEM, FLUID, BLOCK_ENTITY_TYPE, DATA_COMPONENT_TYPE, POTION)) register(r);
    }

    public static final Registry<net.minecraft.potion.Potion> MOB_EFFECT = register(new MobEffectRegistry());
    public static final Registry<IAttribute> ATTRIBUTE = register(new AttributeRegistry());

    private BuiltInRegistries() {}

    /** Torna um registro encontrável pela chave dele. */
    public static <R extends Registry<?>> R register(R registry) {
        ALL.put(
            registry.key()
                .location(),
            registry);
        return registry;
    }

    /** Registro de uma chave; cria um vazio na primeira vez em que alguém pede. */
    @SuppressWarnings("unchecked")
    public static <T> Registry<T> get(ResourceKey<? extends Registry<T>> key) {
        return (Registry<T>) ALL.computeIfAbsent(key.location(), k -> new MappedRegistry<>(key));
    }

    /** Vista de um registro do 1.7.10. */
    private static final class Legacy<T> implements Registry<T> {

        private final ResourceKey<Registry<T>> key;
        private final RegistryNamespaced registry;
        private final RegistryAliases aliases = new RegistryAliases();

        Legacy(ResourceKey<Registry<T>> key, RegistryNamespaced registry) {
            this.key = key;
            this.registry = registry;
        }

        @Override
        public ResourceKey<Registry<T>> key() {
            return key;
        }

        @Override
        public ResourceLocation getKey(T value) {
            String name = registry.getNameForObject(value);
            return name == null ? null : new ResourceLocation(name);
        }

        @Override
        @SuppressWarnings("unchecked")
        public T get(ResourceLocation name) {
            // O registro de blocos responde ar para nomes desconhecidos.
            return containsKey(name) ? (T) registry.getObject(resolve(name).toString()) : null;
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return registry.containsKey(resolve(name).toString());
        }

        private ResourceLocation resolve(ResourceLocation name) {
            return aliases.resolve(name, n -> registry.containsKey(n.toString()));
        }

        @Override
        public void addAlias(ResourceLocation from, ResourceLocation to) {
            aliases.add(from, to);
        }

        @Override
        public int getId(T value) {
            return registry.getIDForObject(value);
        }

        @Override
        @SuppressWarnings("unchecked")
        public T byId(int id) {
            return (T) registry.getObjectById(id);
        }

        @Override
        public Set<ResourceLocation> keySet() {
            Set<ResourceLocation> names = new LinkedHashSet<>();
            for (Object n : registry.getKeys()) names.add(new ResourceLocation((String) n));
            return names;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Iterator<T> iterator() {
            return registry.iterator();
        }

        @Override
        public void add(ResourceLocation name, T value) {
            throw new UnsupportedOperationException("Registre " + name + " pelo GameRegistry");
        }
    }

    /**
     * Vista dos fluidos do Forge, que não têm domínio no nome. Os do port são registrados como "create:nome". O fluido
     * correndo não está no FluidRegistry, mas é achado pelo nome moderno, "flowing_" mais o da fonte.
     */
    private static final class Fluids implements Registry<Fluid> {

        private static final ResourceLocation EMPTY = new ResourceLocation("empty");
        private static final String FLOWING = "flowing_";

        private final RegistryAliases aliases = new RegistryAliases();

        @Override
        public void addAlias(ResourceLocation from, ResourceLocation to) {
            aliases.add(from, to);
        }

        @Override
        public ResourceKey<Registry<Fluid>> key() {
            return Registries.FLUID;
        }

        private static String raw(ResourceLocation name) {
            return name.getResourceDomain()
                .equals("minecraft") ? name.getResourcePath() : name.toString();
        }

        @Override
        public ResourceLocation getKey(Fluid value) {
            if (value == null) return null;
            if (value == com.akashic.modern.world.level.material.Fluids.EMPTY) return EMPTY;
            Fluid source = value.getSource();
            if (!FluidRegistry.isFluidRegistered(source)) return null;
            return new ResourceLocation(source == value ? source.getName() : FlowingTwin.nameFor(source.getName()));
        }

        @Override
        public Fluid get(ResourceLocation name) {
            if (name.equals(EMPTY)) return com.akashic.modern.world.level.material.Fluids.EMPTY;
            return find(aliases.resolve(name, n -> find(n) != null));
        }

        private static Fluid find(ResourceLocation name) {
            Fluid found = FluidRegistry.getFluid(raw(name));
            String path = name.getResourcePath();
            if (found != null || !path.startsWith(FLOWING)) return found;
            Fluid source = FluidRegistry
                .getFluid(raw(new ResourceLocation(name.getResourceDomain(), path.substring(FLOWING.length()))));
            return source == null ? null : source.getFlowing();
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return get(name) != null;
        }

        @Override
        public int getId(Fluid value) {
            return value.getSource()
                .getID();
        }

        @Override
        public Fluid byId(int id) {
            return FluidRegistry.getFluid(id);
        }

        @Override
        public Set<ResourceLocation> keySet() {
            Set<ResourceLocation> names = new LinkedHashSet<>();
            Map<String, Fluid> all = FluidRegistry.getRegisteredFluids();
            for (String n : all.keySet()) names.add(new ResourceLocation(n));
            return names;
        }

        @Override
        public Iterator<Fluid> iterator() {
            return FluidRegistry.getRegisteredFluids()
                .values()
                .iterator();
        }

        @Override
        public void add(ResourceLocation name, Fluid value) {
            throw new UnsupportedOperationException("Registre " + name + " pelo FluidRegistry");
        }
    }
}
