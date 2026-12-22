package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

public class WeatheringCopperStairBlock extends StairBlock implements WeatheringCopper {

    private final WeatherState weatherState;

    public WeatheringCopperStairBlock(WeatherState weatherState, BlockState baseState, Properties properties) {
        super(baseState, properties);
        this.weatherState = weatherState;
    }

    @Override
    public void randomTick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        changeOverTime(state, level, pos, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return WeatheringCopper.getNext(state.getBlock())
            .isPresent();
    }

    @Override
    public WeatherState getAge() {
        return weatherState;
    }
}
