package com.akashic.modern.mixin;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.ModernBlock;

/** Depois de cada mudança de bloco, avisa os vizinhos sobre a forma nova, como faz o jogo moderno. */
@Mixin(World.class)
public abstract class WorldMixin {

    @Inject(method = "markAndNotifyBlock", at = @At("TAIL"), remap = false)
    private void create$updateShapes(int x, int y, int z, Chunk chunk, Block oldBlock, Block newBlock, int flags,
        CallbackInfo ci) {
        ModernBlock.afterBlockChanged((World) (Object) this, new BlockPos(x, y, z), flags);
    }

    @Inject(method = "setBlockMetadataWithNotify", at = @At("RETURN"))
    private void create$updateShapesOnMeta(int x, int y, int z, int meta, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ())
            ModernBlock.afterBlockChanged((World) (Object) this, new BlockPos(x, y, z), flags);
    }
}
