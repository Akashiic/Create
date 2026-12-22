package com.akashic.modern.world.item;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.block.Block;

import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** O que o favo de mel encera. O item é o do Et Futurum; aqui ficam só os blocos do port. */
public final class HoneycombItem {

    /** Bloco encerado de cada bloco. No jogo moderno isto vem de um mapa de dados. */
    public static final Map<Block, Block> WAXED = new IdentityHashMap<>();

    private HoneycombItem() {}

    public static Optional<BlockState> getWaxed(BlockState state) {
        return Optional.ofNullable(WAXED.get(state.getBlock()))
            .map(b -> ((ModernBlock) b).withPropertiesOf(state));
    }

    public static Optional<BlockState> getUnwaxed(BlockState state) {
        for (Map.Entry<Block, Block> e : WAXED.entrySet()) if (e.getValue() == state.getBlock())
            return Optional.of(((ModernBlock) e.getKey()).withPropertiesOf(state));
        return Optional.empty();
    }
}
