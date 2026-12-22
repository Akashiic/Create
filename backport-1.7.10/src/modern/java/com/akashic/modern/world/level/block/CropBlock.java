package com.akashic.modern.world.level.block;

import net.minecraft.block.Block;

import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Plantação que cresce em oito estágios, como o trigo. A batata e a cenoura também contam oito, com quatro desenhos. */
public interface CropBlock {

    int MAX_AGE = 7;
    IntegerProperty AGE = BlockStateProperties.AGE_7;

    default IntegerProperty getAgeProperty() {
        return AGE;
    }

    default int getMaxAge() {
        return MAX_AGE;
    }

    default int getAge(BlockState state) {
        return state.getValue(getAgeProperty());
    }

    default BlockState getStateForAge(int age) {
        return BlockState.of((Block) this)
            .setValue(getAgeProperty(), age);
    }

    default boolean isMaxAge(BlockState state) {
        return getAge(state) >= getMaxAge();
    }
}
