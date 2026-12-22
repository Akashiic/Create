package com.tterrag.registrate.builders;

import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderer;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRendererProvider;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderers;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/** Parte da declaração de entidades de bloco que só pode ser carregada no cliente. */
final class ClientBlockEntityProperties {

    private ClientBlockEntityProperties() {}

    static <T extends TileEntity> void setRenderer(BlockEntityType<T> type,
        NonNullSupplier<NonNullFunction<BlockEntityRendererProvider.Context, BlockEntityRenderer<? super T>>> renderer) {
        BlockEntityRenderers.register(
            type,
            context -> renderer.get()
                .apply(context));
    }
}
