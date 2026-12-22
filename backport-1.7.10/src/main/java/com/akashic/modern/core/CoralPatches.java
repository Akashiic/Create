package com.akashic.modern.core;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.BiomeDictionary;

import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

import cpw.mods.fml.common.IWorldGenerator;

/**
 * Pequenos grupos de coral no fundo raso dos mares que não congelam. O 1.7.10 não tem o oceano quente, onde ficam os
 * recifes, e sem isto não haveria como fazer o fertilizante de árvore do Create.
 */
final class CoralPatches implements IWorldGenerator {

    /** Um grupo a cada tantos chunks de mar. */
    private static final int RARITY = 16;
    private static final int TRIES = 24;
    /** Não passe de 8: um gerador só pode escrever nos quatro chunks que já existem à volta. */
    private static final int SPREAD = 5;
    private static final int DEEPEST = 20;
    private static final float FREEZES = 0.15F;

    private final List<Block> corals;

    CoralPatches(List<Block> corals) {
        this.corals = List.copyOf(corals);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (world.isRemote || world.provider.dimensionId != 0
            || world.getWorldInfo()
                .getTerrainType() == WorldType.FLAT
            || random.nextInt(RARITY) != 0) return;
        int x = (chunkX << 4) + 8 + random.nextInt(16);
        int z = (chunkZ << 4) + 8 + random.nextInt(16);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (!BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN) || biome.temperature <= FREEZES) return;
        for (int i = 0; i < TRIES; i++) place(world, random, x + spread(random), z + spread(random));
    }

    /** Mais perto do meio na maior parte das vezes. */
    private static int spread(Random random) {
        return random.nextInt(SPREAD + 1) - random.nextInt(SPREAD + 1);
    }

    private void place(World world, Random random, int x, int z) {
        BlockPos pos = new BlockPos(x, world.getTopSolidOrLiquidBlock(x, z), z);
        if (!isStillWater(world, pos) || !isStillWater(world, pos.above())
            || !world.getFluidState(pos.above(DEEPEST))
                .isEmpty())
            return;
        BlockState coral = corals.get(random.nextInt(corals.size()))
            .defaultBlockState();
        if (coral.canSurvive(world, pos)) world.setBlock(pos, coral, 2);
    }

    private static boolean isStillWater(World world, BlockPos pos) {
        FluidState fluid = world.getFluidState(pos);
        return fluid.getType() == Fluids.WATER && fluid.isSource() && world.getBlockState(pos)
            .canBeReplaced();
    }
}
