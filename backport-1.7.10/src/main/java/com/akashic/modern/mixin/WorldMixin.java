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
import com.akashic.modern.world.level.block.NeighborUpdates;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.BlockLogic;
import com.akashic.modern.world.level.block.LevelEvent;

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

    @WrapMethod(method = "notifyBlocksOfNeighborChange(IIILnet/minecraft/block/Block;)V")
    private void create$rememberSource(int x, int y, int z, Block block, Operation<Void> original) {
        BlockPos before = NeighborUpdates.swap(new BlockPos(x, y, z));
        try {
            original.call(x, y, z, block);
        } finally {
            NeighborUpdates.swap(before);
        }
    }

    @WrapMethod(method = "notifyBlocksOfNeighborChange(IIILnet/minecraft/block/Block;I)V")
    private void create$rememberSourceExcept(int x, int y, int z, Block block, int side, Operation<Void> original) {
        BlockPos before = NeighborUpdates.swap(new BlockPos(x, y, z));
        try {
            original.call(x, y, z, block, side);
        } finally {
            NeighborUpdates.swap(before);
        }
    }

    /** O evento de quebra do 1.7.10 perde parte do metadata, então o de um bloco nosso vira um que leva o estado todo. */
    @WrapMethod(method = "playAuxSFXAtEntity")
    private void create$keepWholeState(EntityPlayer except, int event, int x, int y, int z, int data,
        Operation<Void> original) {
        if (event == LevelEvent.PARTICLES_DESTROY_BLOCK) {
            World level = (World) (Object) this;
            Block block = level.getBlock(x, y, z);
            // Com o EndlessIDs os 24 bits de baixo são o número do bloco.
            if (block instanceof ModernBlock && Block.getIdFromBlock(block) == (data & 0xFFFFFF)) {
                event = LevelEvent.DESTROY_BLOCK_STATE;
                data = BlockLogic.getId(level.getBlockState(new BlockPos(x, y, z)));
            }
        }
        original.call(except, event, x, y, z, data);
    }
}
