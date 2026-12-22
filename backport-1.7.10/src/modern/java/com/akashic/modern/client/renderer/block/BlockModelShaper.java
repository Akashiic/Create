package com.akashic.modern.client.renderer.block;

import java.util.Comparator;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.resources.model.ModelResourceLocation;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.Property;

/** Dá nome ao modelo de cada estado de bloco. */
public final class BlockModelShaper {

    private BlockModelShaper() {}

    public static ModelResourceLocation stateToModelLocation(BlockState state) {
        return stateToModelLocation(
            new ResourceLocation(Block.blockRegistry.getNameForObject(state.getBlock())),
            state);
    }

    public static ModelResourceLocation stateToModelLocation(ResourceLocation block, BlockState state) {
        return new ModelResourceLocation(block, stateToVariant(state));
    }

    /** As propriedades em ordem alfabética, como em "axis=y,waterlogged=false". */
    public static String stateToVariant(BlockState state) {
        return state.getProperties()
            .stream()
            .sorted(Comparator.comparing(Property::getName))
            .map(p -> p.getName() + "=" + state.valueName(p))
            .collect(Collectors.joining(","));
    }
}
