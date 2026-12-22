package com.akashic.modern.mixin.fluid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.fluids.FluidInteractionRegistry;
import com.akashic.modern.world.level.block.ModernLiquidBlock;

/** A lava reage com os fluidos do port. Com a água, continua valendo a regra do 1.7.10. */
@Mixin(BlockLiquid.class)
public abstract class LiquidMixin {

    @Inject(method = "func_149805_n", at = @At("HEAD"), cancellable = true)
    private void create$react(World world, int x, int y, int z, CallbackInfo ci) {
        Block self = (Block) (Object) this;
        if (world.isRemote || self.getMaterial() != Material.lava || world.getBlock(x, y, z) != self) return;
        BlockPos pos = new BlockPos(x, y, z);
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            if (!(world.getBlock(next.getX(), next.getY(), next.getZ()) instanceof ModernLiquidBlock)) continue;
            if (FluidInteractionRegistry.canInteract(world, pos)) ci.cancel();
            return;
        }
    }
}
