package com.akashic.modern.world.level.block;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Âncora de renascimento. Nem o 1.7.10 nem o Et Futurum têm; é o que o braço mecânico do Create chama. */
public interface RespawnAnchorBlock {

    IntegerProperty CHARGE = BlockStateProperties.RESPAWN_ANCHOR_CHARGES;

    static void charge(Entity source, World level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(CHARGE, state.getValue(CHARGE) + 1), 3);
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1, 1);
    }
}
