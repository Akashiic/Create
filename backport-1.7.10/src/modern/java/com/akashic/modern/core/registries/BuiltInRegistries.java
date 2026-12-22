package com.akashic.modern.core.registries;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.util.RegistryNamespaced;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.ArmorMaterial;
import com.akashic.modern.world.item.CreativeModeTab;
import com.akashic.modern.world.item.CreativeModeTabRegistry;
import com.akashic.modern.world.item.crafting.RecipeSerializer;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.EnchantmentRegistry;
import com.akashic.modern.world.effect.MobEffectRegistry;
import com.akashic.modern.world.entity.ai.attributes.AttributeRegistry;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.core.component.DataComponentType;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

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

    public static final Registry<Enchantment> ENCHANTMENT = EnchantmentRegistry.INSTANCE;
    public static final Registry<RecipeType<?>> RECIPE_TYPE = new MappedRegistry<>(Registries.RECIPE_TYPE);
    public static final Registry<RecipeSerializer<?>> RECIPE_SERIALIZER = new MappedRegistry<>(
        Registries.RECIPE_SERIALIZER);

    private static final Map<ResourceLocation, Registry<?>> ALL = new ConcurrentHashMap<>();

    static {
        for (Registry<?> r : List.of(BLOCK, ITEM, FLUID, BLOCK_ENTITY_TYPE, DATA_COMPONENT_TYPE,
            ENCHANTMENT, RECIPE_TYPE, RECIPE_SERIALIZER)) register(r);
    }

    public static final Registry<ArmorMaterial> ARMOR_MATERIAL = register(
        new MappedRegistry<>(Registries.ARMOR_MATERIAL));
    public static final Registry<CreativeModeTab> CREATIVE_MODE_TAB = register(new CreativeModeTabRegistry());
    public static final Registry<Potion> MOB_EFFECT = register(new MobEffectRegistry());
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
    private static class Legacy<T> implements Registry<T> {

        private final ResourceKey<Registry<T>> key;
        private final RegistryNamespaced registry;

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
            return containsKey(name) ? (T) registry.getObject(name.toString()) : null;
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return registry.containsKey(name.toString());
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
            return Flattening.findItem(name);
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
            for (Item item : this) names.add(getKey(item));
            return names;
        }
    }

    /** Vista dos fluidos do Forge, que não têm domínio no nome. Os do port são registrados como "create:nome". */
    private static final class Fluids implements Registry<Fluid> {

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
            return value == null || !FluidRegistry.isFluidRegistered(value) ? null
                : new ResourceLocation(value.getName());
        }

        @Override
        public Fluid get(ResourceLocation name) {
            return FluidRegistry.getFluid(raw(name));
        }

        @Override
        public boolean containsKey(ResourceLocation name) {
            return FluidRegistry.isFluidRegistered(raw(name));
        }

        @Override
        public int getId(Fluid value) {
            return value.getID();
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
