package com.akashic.modern.client;

import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.gtnewhorizons.angelica.rendering.TileEntityRenderBoundsRegistry;

import cpw.mods.fml.common.Loader;

/**
 * A Angelica guarda a caixa de cada entidade de bloco e só desenha a entidade com o pedaço de chunk em que ela está.
 * As que calculam a própria caixa, como correias e polias, precisam ser consultadas a cada quadro.
 */
final class AngelicaBounds {

    private AngelicaBounds() {}

    static void init() {
        if (!Loader.isModLoaded("angelica")) return;
        BlockEntityType.onFirstCreated = type -> {
            if (ModernBlockEntity.hasOwnRenderBounds(type)) Angelica.registerDynamic(type);
        };
    }

    /** Separada para a classe da Angelica só carregar quando ela existe. */
    private static final class Angelica {

        static void registerDynamic(Class<?> type) {
            TileEntityRenderBoundsRegistry.registerDynamicClass(type.getName());
        }
    }
}
