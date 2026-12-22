package com.akashic.modern.world.level.block;

import net.minecraft.entity.Entity;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.portal.DimensionTransition;

/** Bloco que leva a outro mundo. Entre os do jogo, só o portal do Nether é um; ver {@code NetherPortalExt}. */
public interface Portal {

    /**
     * Para onde {@code entity} vai ao entrar no portal em {@code pos}. Constrói o outro lado se ele não existir, mas não
     * leva ninguém até lá.
     *
     * @return {@code null} se não há como chegar
     */
    DimensionTransition getPortalDestination(WorldServer level, Entity entity, BlockPos pos);
}
