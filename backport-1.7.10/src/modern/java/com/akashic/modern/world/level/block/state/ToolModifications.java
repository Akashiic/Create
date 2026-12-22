package com.akashic.modern.world.level.block.state;

import java.util.Map;

import net.minecraft.block.Block;

import com.akashic.modern.neoforge.common.ItemAbilities;
import com.akashic.modern.neoforge.common.ItemAbility;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.WeatheringCopper;

/** O que cada ferramenta faz de um bloco: raspar a oxidação do cobre e tirar a cera dele. */
final class ToolModifications {

    private ToolModifications() {}

    static BlockState apply(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        if (state.getBlock() instanceof ModernBlock block) {
            BlockState own = block.getToolModifiedState(state, context, ability, simulate);
            if (own != null) return own;
        }
        if (ability == ItemAbilities.AXE_SCRAPE) return WeatheringCopper.getPrevious(state)
            .orElse(null);
        if (ability == ItemAbilities.AXE_WAX_OFF)
            for (Map.Entry<Block, Block> e : WeatheringCopper.WAXED.entrySet()) if (e.getValue() == state.getBlock()
                && e.getKey() instanceof ModernBlock plain) return plain.withPropertiesOf(state);
        return null;
    }
}
