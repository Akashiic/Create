package com.akashic.modern.mixin;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

/** Dá à entidade de bloco a posição e o estado dela antes de o chunk aceitá-la. */
@Mixin(Chunk.class)
public abstract class ChunkMixin {

    @Inject(method = "func_150812_a", at = @At("HEAD"))
    private void create$enterChunk(int x, int y, int z, TileEntity be, CallbackInfo ci) {
        if (be instanceof ModernBlockEntity modern) modern.enterChunk((Chunk) (Object) this, x, y, z);
    }
}
