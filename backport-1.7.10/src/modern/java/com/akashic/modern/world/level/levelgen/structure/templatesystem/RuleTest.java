package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import java.util.Random;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.TagKey;
import com.mojang.serialization.Codec;

/** Condição para trocar um bloco durante a geração. */
public abstract class RuleTest {

    /** O port só usa condições por tag. */
    public static final Codec<RuleTest> CODEC = ResourceLocation.CODEC.fieldOf("tag")
        .codec()
        .xmap(
            name -> new TagMatchTest(TagKey.create(Registries.BLOCK, name)),
            test -> ((TagMatchTest) test).tag.location());

    public abstract boolean test(com.akashic.modern.world.level.block.state.BlockState state, Random random);
}
