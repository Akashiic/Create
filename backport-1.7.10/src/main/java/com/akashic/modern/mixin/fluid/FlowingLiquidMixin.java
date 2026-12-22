package com.akashic.modern.mixin.fluid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.block.ModernLiquidBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** A água e a lava do jogo só tomam o lugar de um fluido do port quando caem em cima dele. */
@Mixin(BlockDynamicLiquid.class)
public abstract class FlowingLiquidMixin {

    @ModifyReturnValue(method = "func_149807_p", at = @At("RETURN"))
    private boolean create$portFluidsStopTheFlow(boolean blocked, World world, int x, int y, int z) {
        return blocked || world.getBlock(x, y, z) instanceof ModernLiquidBlock && world.getBlock(x, y + 1, z)
            .getMaterial() != ((Block) (Object) this).getMaterial();
    }
}
