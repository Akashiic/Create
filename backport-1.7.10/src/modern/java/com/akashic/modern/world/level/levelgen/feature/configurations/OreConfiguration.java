package com.akashic.modern.world.level.levelgen.feature.configurations;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.RuleTest;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Veio de minério: o que troca pelo quê, e quantos blocos tem. */
public class OreConfiguration implements FeatureConfiguration {

    public static final Codec<OreConfiguration> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Codec.list(TargetBlockState.CODEC)
                .fieldOf("targets")
                .forGetter(c -> c.targetStates),
            Codec.intRange(0, 64)
                .fieldOf("size")
                .forGetter(c -> c.size),
            Codec.floatRange(0, 1)
                .fieldOf("discard_chance_on_air_exposure")
                .forGetter(c -> c.discardChanceOnAirExposure))
            .apply(i, OreConfiguration::new));

    public final List<TargetBlockState> targetStates;
    public final int size;
    public final float discardChanceOnAirExposure;

    public OreConfiguration(List<TargetBlockState> targetStates, int size, float discardChanceOnAirExposure) {
        this.targetStates = targetStates;
        this.size = size;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }

    public OreConfiguration(List<TargetBlockState> targetStates, int size) {
        this(targetStates, size, 0);
    }

    public static TargetBlockState target(RuleTest target, BlockState state) {
        return new TargetBlockState(target, state);
    }

    public static class TargetBlockState {

        public static final Codec<TargetBlockState> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                RuleTest.CODEC.fieldOf("target")
                    .forGetter(t -> t.target),
                NbtCodec.of(tag -> BlockState.readNbt((NBTTagCompound) tag), BlockState::writeNbt)
                    .fieldOf("state")
                    .forGetter(t -> t.state))
                .apply(i, TargetBlockState::new));

        public final RuleTest target;
        public final BlockState state;

        TargetBlockState(RuleTest target, BlockState state) {
            this.target = target;
            this.state = state;
        }
    }
}
