package com.tterrag.registrate.builders;

import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.client.color.block.BlockColor;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.client.extensions.common.IClientBlockExtensions;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.level.block.BlockTemplates;
import com.akashic.modern.world.level.block.ModernBlock;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import cpw.mods.fml.common.FMLCommonHandler;

public class BlockBuilder<T extends Block, P> extends AbstractBuilder<Block, T, P, BlockBuilder<T, P>> {

    private final NonNullFunction<ModernBlock.Properties, T> factory;
    private NonNullSupplier<ModernBlock.Properties> initialProperties = ModernBlock.Properties::of;
    private NonNullFunction<ModernBlock.Properties, ModernBlock.Properties> propertiesCallback = p -> p;

    protected BlockBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        NonNullFunction<ModernBlock.Properties, T> factory) {
        super(owner, parent, name, callback, Registries.BLOCK);
        this.factory = factory;
    }

    public static <T extends Block, P> BlockBuilder<T, P> create(AbstractRegistrate<?> owner, P parent, String name,
        BuilderCallback callback, NonNullFunction<ModernBlock.Properties, T> factory) {
        return new BlockBuilder<>(owner, parent, name, callback, factory);
    }

    public BlockBuilder<T, P> properties(NonNullUnaryOperator<ModernBlock.Properties> func) {
        propertiesCallback = propertiesCallback.andThen(func);
        return this;
    }

    /** Parte das propriedades de outro bloco, e não das vazias. */
    public BlockBuilder<T, P> initialProperties(NonNullSupplier<? extends Block> block) {
        initialProperties = () -> ModernBlock.Properties.ofFullCopy(BlockTemplates.of(block.get()));
        return this;
    }

    public BlockBuilder<T, P> addLayer(Supplier<Supplier<RenderType>> layer) {
        // RenderType só existe no cliente, então o supplier de dentro não pode ser aberto no servidor.
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(block -> ClientBlockProperties.setLayer(block, layer));
        return this;
    }

    /** Cor das faces com "tintindex". */
    public BlockBuilder<T, P> color(NonNullSupplier<Supplier<BlockColor>> color) {
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(block -> ClientBlockProperties.setColor(block, color));
        return this;
    }

    /** Partículas próprias ao bater e ao quebrar. */
    public BlockBuilder<T, P> clientExtension(NonNullSupplier<Supplier<IClientBlockExtensions>> extension) {
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(block -> ClientBlockProperties.setExtension(block, extension));
        return this;
    }

    public BlockBuilder<T, P> simpleItem() {
        return item().build();
    }

    public ItemBuilder<BlockItem, BlockBuilder<T, P>> item() {
        return item(BlockItem::new);
    }

    public <I extends Item> ItemBuilder<I, BlockBuilder<T, P>> item(
        NonNullBiFunction<? super T, ItemProperties, ? extends I> factory) {
        return getOwner().<I, BlockBuilder<T, P>>item(this, getName(), p -> factory.apply(getEntry(), p));
    }

    public <BE extends TileEntity> BlockBuilder<T, P> simpleBlockEntity(
        BlockEntityBuilder.BlockEntityFactory<BE> factory) {
        return blockEntity(factory).build();
    }

    public <BE extends TileEntity> BlockEntityBuilder<BE, BlockBuilder<T, P>> blockEntity(
        BlockEntityBuilder.BlockEntityFactory<BE> factory) {
        return getOwner().<BE, BlockBuilder<T, P>>blockEntity(this, getName(), factory)
            .validBlock(asSupplier());
    }

    @Override
    protected T createEntry() {
        return factory.apply(propertiesCallback.apply(initialProperties.get()));
    }

    @Override
    protected RegistryEntry<Block, T> createEntryWrapper(DeferredHolder<Block, T> delegate) {
        return new BlockEntry<>(getOwner(), delegate.getKey());
    }

    @Override
    public BlockEntry<T> register() {
        return (BlockEntry<T>) super.register();
    }
}
