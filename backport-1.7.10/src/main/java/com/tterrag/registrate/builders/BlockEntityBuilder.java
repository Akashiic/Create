package com.tterrag.registrate.builders;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderer;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRendererProvider;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import cpw.mods.fml.common.FMLCommonHandler;

public class BlockEntityBuilder<T extends TileEntity, P>
    extends AbstractBuilder<BlockEntityType<?>, BlockEntityType<T>, P, BlockEntityBuilder<T, P>> {

    @FunctionalInterface
    public interface BlockEntityFactory<T extends TileEntity> {

        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    private final BlockEntityFactory<T> factory;
    private final Set<NonNullSupplier<? extends Block>> validBlocks = new LinkedHashSet<>();

    protected BlockEntityBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        BlockEntityFactory<T> factory) {
        super(owner, parent, name, callback, Registries.BLOCK_ENTITY_TYPE);
        this.factory = factory;
    }

    public static <T extends TileEntity, P> BlockEntityBuilder<T, P> create(AbstractRegistrate<?> owner, P parent,
        String name, BuilderCallback callback, BlockEntityFactory<T> factory) {
        return new BlockEntityBuilder<>(owner, parent, name, callback, factory);
    }

    public BlockEntityBuilder<T, P> validBlock(NonNullSupplier<? extends Block> block) {
        validBlocks.add(block);
        return this;
    }

    @SafeVarargs
    public final BlockEntityBuilder<T, P> validBlocks(Supplier<? extends Block>... blocks) {
        for (Supplier<? extends Block> block : blocks) validBlock(block::get);
        return this;
    }

    public BlockEntityBuilder<T, P> renderer(
        NonNullSupplier<NonNullFunction<BlockEntityRendererProvider.Context, BlockEntityRenderer<? super T>>> renderer) {
        // As classes de renderizador só existem no cliente.
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(type -> ClientBlockEntityProperties.setRenderer(type, renderer));
        return this;
    }

    @Override
    protected BlockEntityType<T> createEntry() {
        Set<Block> blocks = new LinkedHashSet<>();
        for (NonNullSupplier<? extends Block> block : validBlocks) blocks.add(block.get());
        NonNullSupplier<BlockEntityType<T>> self = asSupplier();
        return new BlockEntityType<>((pos, state) -> factory.create(self.get(), pos, state), blocks);
    }

    @Override
    protected RegistryEntry<BlockEntityType<?>, BlockEntityType<T>> createEntryWrapper(
        DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> delegate) {
        return new BlockEntityEntry<>(getOwner(), delegate.getKey());
    }

    @Override
    public BlockEntityEntry<T> register() {
        return (BlockEntityEntry<T>) super.register();
    }
}
