package com.tterrag.registrate.builders;

import java.util.function.Consumer;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.akashic.modern.neoforge.fluids.BaseFlowingFluid;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.ModernBucketItem;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.ModernLiquidBlock;
import com.akashic.modern.world.level.material.MapColor;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.FluidEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/**
 * Declara um fluido: o tipo, a fonte, o fluido correndo e, se pedidos, o bloco e o balde. A declaração leva o nome do
 * fluido correndo, "flowing_" mais o nome pedido, que é o da fonte.
 *
 * @param <T> classe do fluido correndo
 */
public class FluidBuilder<T extends BaseFlowingFluid, P> extends AbstractBuilder<Fluid, T, P, FluidBuilder<T, P>> {

    @FunctionalInterface
    public interface FluidTypeFactory {

        FluidType create(FluidType.Properties properties, ResourceLocation stillTexture,
            ResourceLocation flowingTexture);
    }

    private final String sourceName;
    private final String bucketName;
    private final ResourceLocation stillTexture;
    private final ResourceLocation flowingTexture;
    private final FluidTypeFactory typeFactory;
    private final NonNullFunction<BaseFlowingFluid.Properties, T> flowingFactory;
    private NonNullFunction<BaseFlowingFluid.Properties, ? extends BaseFlowingFluid> sourceFactory;
    private NonNullConsumer<FluidType.Properties> typeProperties;
    private NonNullConsumer<BaseFlowingFluid.Properties> fluidProperties = p -> {};
    private FluidType type;

    public FluidBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        ResourceLocation stillTexture, ResourceLocation flowingTexture, FluidTypeFactory typeFactory,
        NonNullFunction<BaseFlowingFluid.Properties, T> flowingFactory) {
        super(owner, parent, "flowing_" + name, callback, Registries.FLUID);
        this.sourceName = name;
        this.bucketName = name + "_bucket";
        this.stillTexture = stillTexture;
        this.flowingTexture = flowingTexture;
        this.typeFactory = typeFactory;
        this.flowingFactory = flowingFactory;
        this.typeProperties = p -> p.descriptionId("fluid." + owner.getModid() + "." + name.replace('/', '.'));
    }

    public static <P> FluidBuilder<BaseFlowingFluid.Flowing, P> create(AbstractRegistrate<?> owner, P parent,
        String name, BuilderCallback callback, ResourceLocation stillTexture, ResourceLocation flowingTexture) {
        return create(owner, parent, name, callback, stillTexture, flowingTexture, FluidBuilder::defaultType);
    }

    public static <P> FluidBuilder<BaseFlowingFluid.Flowing, P> create(AbstractRegistrate<?> owner, P parent,
        String name, BuilderCallback callback, ResourceLocation stillTexture, ResourceLocation flowingTexture,
        FluidTypeFactory typeFactory) {
        FluidBuilder<BaseFlowingFluid.Flowing, P> builder = new FluidBuilder<>(
            owner,
            parent,
            name,
            callback,
            stillTexture,
            flowingTexture,
            typeFactory,
            BaseFlowingFluid.Flowing::new);
        return builder.source(BaseFlowingFluid.Source::new);
    }

    private static FluidType defaultType(FluidType.Properties properties, ResourceLocation still,
        ResourceLocation flowing) {
        return new FluidType(properties) {

            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {

                    @Override
                    public ResourceLocation getStillTexture() {
                        return still;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return flowing;
                    }
                });
            }
        };
    }

    public FluidBuilder<T, P> properties(NonNullConsumer<FluidType.Properties> func) {
        typeProperties = then(typeProperties, func);
        return this;
    }

    public FluidBuilder<T, P> fluidProperties(NonNullConsumer<BaseFlowingFluid.Properties> func) {
        fluidProperties = then(fluidProperties, func);
        return this;
    }

    private static <X> NonNullConsumer<X> then(NonNullConsumer<X> first, NonNullConsumer<X> second) {
        return x -> {
            first.accept(x);
            second.accept(x);
        };
    }

    public FluidBuilder<T, P> source(NonNullFunction<BaseFlowingFluid.Properties, ? extends BaseFlowingFluid> factory) {
        sourceFactory = factory;
        return this;
    }

    // Bloco e balde

    public BlockBuilder<ModernLiquidBlock, FluidBuilder<T, P>> block() {
        return block(ModernLiquidBlock::new);
    }

    /** O bloco parte das propriedades da água, como no original. */
    public <B extends ModernLiquidBlock> BlockBuilder<B, FluidBuilder<T, P>> block(
        NonNullBiFunction<? super Fluid, ModernBlock.Properties, ? extends B> factory) {
        NonNullSupplier<B> block = () -> getOwner().<net.minecraft.block.Block, B>get(sourceName, Registries.BLOCK)
            .get();
        fluidProperties(p -> p.block(block));
        return getOwner().<B, FluidBuilder<T, P>>block(this, sourceName, p -> factory.apply(getEntry(), p))
            .properties(
                p -> p.mapColor(MapColor.WATER)
                    .strength(100)
                    .lightLevel(state -> type().getLightLevel()));
    }

    public ItemBuilder<ModernBucketItem, FluidBuilder<T, P>> bucket() {
        return bucket(ModernBucketItem::new);
    }

    public <I extends Item> ItemBuilder<I, FluidBuilder<T, P>> bucket(
        NonNullBiFunction<? super Fluid, ItemProperties, ? extends I> factory) {
        NonNullSupplier<I> bucket = () -> getOwner().<Item, I>get(bucketName, Registries.ITEM)
            .get();
        fluidProperties(p -> p.bucket(bucket));
        return getOwner().<I, FluidBuilder<T, P>>item(this, bucketName, p -> factory.apply(source().get(), p))
            .properties(
                p -> p.craftRemainder(Items.BUCKET)
                    .stacksTo(1));
    }

    // Registro

    private NonNullSupplier<BaseFlowingFluid> source() {
        return () -> getOwner().<Fluid, BaseFlowingFluid>get(sourceName, Registries.FLUID)
            .get();
    }

    private FluidType type() {
        if (type == null) {
            FluidType.Properties properties = FluidType.Properties.create();
            typeProperties.accept(properties);
            type = typeFactory.create(properties, stillTexture, flowingTexture);
        }
        return type;
    }

    private BaseFlowingFluid.Properties makeProperties(String name) {
        BaseFlowingFluid.Properties properties = new BaseFlowingFluid.Properties(this::type, source(), asSupplier());
        fluidProperties.accept(properties);
        return properties.registryName(new ResourceLocation(getOwner().getModid(), name));
    }

    @Override
    protected T createEntry() {
        return flowingFactory.apply(makeProperties(getName()));
    }

    @Override
    protected RegistryEntry<Fluid, T> createEntryWrapper(DeferredHolder<Fluid, T> delegate) {
        return new FluidEntry<>(getOwner(), delegate.getKey());
    }

    /** As tags valem para a fonte e para o fluido correndo. */
    @Override
    protected void applyTag(TagKey<Fluid> tag, T entry) {
        TagManager.add(tag, source().get());
        TagManager.add(tag, entry);
    }

    @Override
    protected void applyTagRemoval(TagKey<Fluid> tag, T entry) {
        TagManager.remove(tag, source().get());
        TagManager.remove(tag, entry);
    }

    @Override
    public FluidEntry<T> register() {
        if (sourceFactory == null) throw new IllegalStateException("O fluido " + sourceName + " não tem fonte");
        getCallback().<Fluid, BaseFlowingFluid>accept(
            sourceName,
            Registries.FLUID,
            null,
            () -> sourceFactory.apply(makeProperties(sourceName)),
            holder -> new RegistryEntry<>(getOwner(), holder.getKey()));
        // O Forge só pode conhecer o balde e o bloco depois que eles existem.
        onRegisterAfter(
            Registries.ITEM,
            entry -> source().get()
                .linkToForge());
        return (FluidEntry<T>) super.register();
    }
}
