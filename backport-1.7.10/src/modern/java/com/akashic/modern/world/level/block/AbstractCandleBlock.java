package com.akashic.modern.world.level.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;

/** Vela. Nem o 1.7.10 nem o Et Futurum têm; vale para as de outros mods que entrem nas tags. */
public interface AbstractCandleBlock {

    BooleanProperty LIT = BlockStateProperties.LIT;

    static boolean isLit(BlockState state) {
        return state.hasProperty(LIT) && (state.is(BlockTags.CANDLES) || state.is(BlockTags.CANDLE_CAKES))
            && state.getValue(LIT);
    }

    static void extinguish(EntityPlayer player, BlockState state, World level, BlockPos pos) {
        level.setBlock(pos, state.setValue(LIT, false), 11);
        level.spawnParticle("smoke", pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0.1, 0);
        level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
    }
}
