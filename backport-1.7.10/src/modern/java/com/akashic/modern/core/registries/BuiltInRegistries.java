package com.akashic.modern.core.registries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.item.Item;
import net.minecraft.util.RegistryNamespaced;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.akashic.modern.commands.synchronization.ArgumentTypeInfo;
import com.akashic.modern.core.Aliases;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.LegacyNames;
import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.WritableRegistry;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.ArmorMaterial;
import com.akashic.modern.world.item.CreativeModeTab;
import com.akashic.modern.world.item.CreativeModeTabRegistry;
import com.akashic.modern.world.item.crafting.RecipeSerializer;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.EnchantmentRegistry;
import com.akashic.modern.core.particles.ParticleType;
import com.akashic.modern.world.damagesource.DamageType;
import com.akashic.modern.world.damagesource.DamageTypes;
import com.akashic.modern.world.effect.MobEffectRegistry;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.EntityTypeRegistry;
import com.akashic.modern.world.entity.ai.attributes.AttributeRegistry;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.item.alchemy.Potion;
import com.akashic.modern.world.level.levelgen.feature.Feature;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.akashic.modern.world.level.saveddata.maps.MapDecorationType;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.material.FlowingTwin;

/** Os registros do jogo. */
public final class BuiltInRegistries {

    public static final Registry<Block> BLOCK = new Legacy<>(Registries.BLOCK, Block.blockRegistry);
    public static final Registry<Item> ITEM = new Items();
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

    public static final Registry<MenuType<?>> MENU = new MappedRegistry<>(Registries.MENU);
    public static final Registry<Potion> POTION = new MappedRegistry<>(Registries.POTION);
    public static final Registry<Enchantment> ENCHANTMENT = EnchantmentRegistry.INSTANCE;
    public static final Registry<RecipeType<?>> RECIPE_TYPE = new MappedRegistry<>(Registries.RECIPE_TYPE);
    public static final Registry<RecipeSerializer<?>> RECIPE_SERIALIZER = new MappedRegistry<>(
        Registries.RECIPE_SERIALIZER);

    private static final Map<ResourceLocation, Registry<?>> ALL = new ConcurrentHashMap<>();
    /** Todos os registros, pela chave de cada um. */
    public static final Registry<Registry<?>> REGISTRY = new Root();

    static {
        BlockEntityType.vanilla()
            .forEach((name, type) -> ((WritableRegistry<BlockEntityType<?>>) BLOCK_ENTITY_TYPE)
                .add(new ResourceLocation(name), type));
        for (Registry<?> r : List.of(BLOCK, ITEM, FLUID, BLOCK_ENTITY_TYPE, DATA_COMPONENT_TYPE, MENU, POTION,
            ENCHANTMENT, RECIPE_TYPE, RECIPE_SERIALIZER)) register(r);
    }

    public static final Registry<ArmorMaterial> ARMOR_MATERIAL = register(
        new MappedRegistry<>(Registries.ARMOR_MATERIAL));
    public static final Registry<CreativeModeTab> CREATIVE_MODE_TAB = register(new CreativeModeTabRegistry());
    public static final Registry<net.minecraft.potion.Potion> MOB_EFFECT = register(new MobEffectRegistry());
    public static final Registry<IAttribute> ATTRIBUTE = register(new AttributeRegistry());
    public static final Registry<Feature<?>> FEATURE = get(Registries.FEATURE);
    public static final Registry<EntityType<?>> ENTITY_TYPE = register(new EntityTypeRegistry());
    public static final Registry<DamageType> DAMAGE_TYPE = register(DamageTypes.createRegistry());
    public static final Registry<ParticleType<?>> PARTICLE_TYPE = register(
        new MappedRegistry<>(Registries.PARTICLE_TYPE));
    public static final Registry<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPE = register(
        new MappedRegistry<>(Registries.COMMAND_ARGUMENT_TYPE));

    /** No 1.7.10 não há gatilhos de conquista; o registro existe porque o Create espera a vez dele para criar as suas. */
    public static final Registry<Object> TRIGGER_TYPES = register(new MappedRegistry<>(Registries.TRIGGER_TYPE));
    public static final Registry<StructureProcessorType<?>> STRUCTURE_PROCESSOR = register(
        new MappedRegistry<>(Registries.STRUCTURE_PROCESSOR));
    public static final Registry<MapDecorationType> MAP_DECORATION_TYPE = register(
        new MappedRegistry<>(Registries.MAP_DECORATION_TYPE));

    private BuiltInRegistries() {}

    /** Torna um registro encontrável pela chave dele. */
    public static <R extends Registry<?>> R register(R registry) {
        ResourceLocation name = registry.key()
            .location();
        Registry<?> before = ALL.put(name, registry);
        // Um vazio pode ter sido criado por quem só tinha a chave; com objetos dentro, eles se perderiam.
        if (before != null && before != registry && before.size() > 0)
            throw new IllegalStateException("O registro " + name + " já existe e já tem objetos");
        return registry;
    }

    /** Registro de uma chave; cria um vazio na primeira vez em que alguém pede. */
    @SuppressWarnings("unchecked")
    public static <T> Registry<T> get(ResourceKey<? extends Registry<T>> key) {
        return (Registry<T>) ALL.computeIfAbsent(key.location(), k -> new MappedRegistry<>(key));
    }

    /** Vista do conjunto de registros. A ordem é a alfabética. */
    private static final class Root implements WritableRegistry<Registry<?>> {

        private static final ResourceKey<Registry<Registry<?>>> KEY = ResourceKey
            .createRegistryKey(new ResourceLocation("root"));

        private static List<ResourceLocation> names() {
            return ALL.keySet()
                .stream()
                .sorted(
                    Comparator.comparing(ResourceLocation::getResourceDomain)
                        .thenComparing(ResourceLocation::getResourcePath))
                .toList();
        }

        @Override
        public ResourceKey<Registry<Registry<?>>> key() {
            return KEY;
        }

        @Override
        public ResourceLocation getKey(Registry<?> value) {
            ResourceLocation name = value.key()
                .location();
            return ALL.get(name) == value ? name : null;
        }

        @Override
        public Registry<?> get(ResourceLocation name) {
            return ALL.get(name);
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return ALL.containsKey(name);
        }

        @Override
        public int getId(Registry<?> value) {
            return names().indexOf(getKey(value));
        }

        @Override
        public Registry<?> byId(int id) {
            List<ResourceLocation> names = names();
            return id >= 0 && id < names.size() ? ALL.get(names.get(id)) : null;
        }

        @Override
        public Set<ResourceLocation> keySet() {
            return new LinkedHashSet<>(names());
        }

        @Override
        public Iterator<Registry<?>> iterator() {
            List<Registry<?>> all = new ArrayList<>();
            for (ResourceLocation name : names()) all.add(ALL.get(name));
            return all.iterator();
        }

        @Override
        public void add(ResourceLocation name, Registry<?> value) {
            if (!name.equals(
                value.key()
                    .location()))
                throw new IllegalArgumentException("O registro " + value.key() + " não pode ter o nome " + name);
            BuiltInRegistries.register(value);
        }
    }

    /** Vista de um registro do 1.7.10. */
    private static class Legacy<T> implements Registry<T> {

        private final ResourceKey<Registry<T>> key;
        private final RegistryNamespaced registry;
        final Aliases aliases = new Aliases();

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
            // Quem faz as vezes de um bloco moderno responde pelo nome dele, mesmo que nada instalado o tenha.
            if (value instanceof Flattening.FlatBlock flat) return new ResourceLocation(flat.name);
            String name = registry.getNameForObject(value);
            return name == null ? null : new ResourceLocation(name);
        }

        @Override
        @SuppressWarnings("unchecked")
        public T get(ResourceLocation name) {
            // O registro de blocos responde ar para nomes desconhecidos.
            String found = LegacyNames.find(registry, resolve(name).toString());
            return found == null ? null : (T) registry.getObject(found);
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return LegacyNames.find(registry, resolve(name).toString()) != null;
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

        private ResourceLocation resolve(ResourceLocation name) {
            return aliases.resolve(name, n -> LegacyNames.find(registry, n.toString()) != null);
        }

        @Override
        public void addAlias(ResourceLocation from, ResourceLocation to) {
            aliases.add(from, to);
        }
    }

    /**
     * Itens pelo nome moderno. Um nome que no 1.7.10 é um item com certo metadata vira um {@link Flattening.FlatItem}.
     * Percorrer o registro continua dando os itens do 1.7.10.
     */
    private static final class Items extends Legacy<Item> {

        private static final ResourceLocation AIR = new ResourceLocation("air");

        Items() {
            super(Registries.ITEM, Item.itemRegistry);
        }

        @Override
        public ResourceLocation getKey(Item value) {
            return value == null ? AIR : Flattening.modernName(value);
        }

        @Override
        public ResourceLocation getDefaultKey() {
            return AIR;
        }

        @Override
        public Item get(ResourceLocation name) {
            return Flattening.findItem(aliases.resolve(name, n -> Flattening.findItem(n) != null));
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return get(name) != null;
        }

        @Override
        public int getId(Item value) {
            return Flattening.itemId(value);
        }

        @Override
        public Item byId(int id) {
            return Flattening.itemById(id);
        }

        @Override
        public Set<ResourceLocation> keySet() {
            Set<ResourceLocation> names = new LinkedHashSet<>();
            for (Item item : this) {
                // O nome do 1.7.10 para um item que hoje são vários não existe no jogo moderno.
                List<ResourceLocation> parts = Flattening.partNames(item);
                names.addAll(parts.isEmpty() ? List.of(getKey(item)) : parts);
            }
            return names;
        }
    }

    /**
     * Vista dos fluidos do Forge, que não têm domínio no nome. Os do port são registrados como "create:nome". O fluido
     * correndo não está no FluidRegistry, mas é achado pelo nome moderno, "flowing_" mais o da fonte.
     */
    private static final class Fluids implements Registry<Fluid> {

        private static final ResourceLocation EMPTY = new ResourceLocation("empty");
        private static final String FLOWING = "flowing_";

        private final Aliases aliases = new Aliases();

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
            return find(resolve(name));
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

        private ResourceLocation resolve(ResourceLocation name) {
            return aliases.resolve(name, n -> find(n) != null);
        }

        @Override
        public void addAlias(ResourceLocation from, ResourceLocation to) {
            aliases.add(from, to);
        }
    }
}
