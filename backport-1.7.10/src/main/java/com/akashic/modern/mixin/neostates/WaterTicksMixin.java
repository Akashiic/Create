package com.akashic.modern.mixin.neostates;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.compat.neostates.NeoStatesWater;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** A NeoStates só conhece a forma dos blocos do jogo. Nos do port, a água sai e entra pelas faces que a forma deixa. */
@Pseudo
@Mixin(targets = "com.akashic.neostates.water.WaterTicks", remap = false)
public abstract class WaterTicksMixin {

    private static final String CLOSED_BLOCK = "Lcom/akashic/neostates/water/HolderShapes;closed(Lnet/minecraft/block/Block;II)Z";
    private static final String CLOSED_KIND = "Lcom/akashic/neostates/water/HolderShapes;closed(III)Z";
    private static final String SET = "Lcom/akashic/neostates/api/NeoStates;setWaterlogged(Lnet/minecraft/world/World;IIIZ)Z";

    @WrapOperation(
        method = "opens",
        at = @At(value = "INVOKE", target = CLOSED_BLOCK, ordinal = 0, remap = false),
        remap = false)
    private static boolean create$hostFace(Block block, int meta, int face, Operation<Boolean> original, World world,
        int x, int y, int z, Block host, int hostMeta, int side) {
        return NeoStatesWater.isOurs(block) ? NeoStatesWater.closed(world, new BlockPos(x, y, z), face)
            : original.call(block, meta, face);
    }

    @WrapOperation(
        method = "opens",
        at = @At(value = "INVOKE", target = CLOSED_BLOCK, ordinal = 1, remap = false),
        remap = false)
    private static boolean create$sourceFace(Block block, int meta, int face, Operation<Boolean> original, World world,
        int x, int y, int z, Block host, int hostMeta, int side) {
        if (!NeoStatesWater.isOurs(block)) return original.call(block, meta, face);
        // A face é a que a fonte vira para o bloco; a fonte está do lado contrário.
        BlockPos source = new BlockPos(x, y, z).relative(
            Direction.from3DDataValue(face)
                .getOpposite());
        return NeoStatesWater.closed(world, source, face);
    }

    @WrapOperation(
        method = "spread",
        at = @At(value = "INVOKE", target = CLOSED_KIND, remap = false),
        remap = false)
    private static boolean create$spreadFace(int kind, int meta, int face, Operation<Boolean> original, World world,
        int x, int y, int z) {
        return NeoStatesWater.isOurs(world.getBlock(x, y, z))
            ? NeoStatesWater.closed(world, new BlockPos(x, y, z), face)
            : original.call(kind, meta, face);
    }

    @WrapOperation(method = "fill", at = @At(value = "INVOKE", target = SET, remap = false), remap = false)
    private static boolean create$fillPortBlock(World world, int x, int y, int z, boolean water,
        Operation<Boolean> original) {
        return NeoStatesWater.isOurs(world.getBlock(x, y, z)) ? NeoStatesWater.fill(world, new BlockPos(x, y, z))
            : original.call(world, x, y, z, water);
    }
}
