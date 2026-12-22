package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import java.util.Random;

import net.minecraft.block.Block;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.level.block.state.BlockState;

public class TagMatchTest extends RuleTest {

    final TagKey<Block> tag;

    public TagMatchTest(TagKey<Block> tag) {
        this.tag = tag;
    }

    @Override
    public boolean test(BlockState state, Random random) {
        return state.is(tag);
    }
}
