package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

public class WeatheringCopperFullBlock extends ModernBlock implements WeatheringCopper {

    private final WeatherState weatherState;

    public WeatheringCopperFullBlock(WeatherState weatherState, Properties properties) {
        super(properties);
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
