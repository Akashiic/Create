package com.akashic.modern.mixin.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.block.LegacyRail;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Faz os trilhos do jogo se ligarem aos da camada, e virarem os dela quando preciso. */
@Mixin(BlockRailBase.Rail.class)
public abstract class RailMixin {

    @ModifyExpressionValue(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block create$modernRail(Block block) {
        return LegacyRail.view(block);
    }

    @WrapOperation(
        method = { "func_150645_c", "func_150655_a" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockMetadata(III)I"))
    private int create$shape(World level, int x, int y, int z, Operation<Integer> original) {
        return LegacyRail.view(level.getBlock(x, y, z)) instanceof LegacyRail rail
            ? rail.getBasicRailMetadata(level, null, x, y, z)
            : original.call(level, x, y, z);
    }

    @WrapOperation(
        method = { "func_150645_c", "func_150655_a" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockMetadataWithNotify(IIIII)Z"))
    private boolean create$setShape(World level, int x, int y, int z, int shape, int flags, Operation<Boolean> original) {
        return LegacyRail.isModern(level.getBlock(x, y, z)) ? LegacyRail.setShape(level, x, y, z, shape, flags)
            : original.call(level, x, y, z, shape, flags);
    }
}
