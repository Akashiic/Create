package com.akashic.modern.mixin;

import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockFurnace;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.level.block.ModernBlock;

/**
 * No 1.7.10, estes blocos escolhem para onde olhar assim que entram no mundo, conforme as paredes em volta. No jogo
 * moderno quem põe o bloco já disse a direção: sem isto, um baú numa estrutura ou numa geringonça desmontada se viraria.
 */
@Mixin({ BlockChest.class, BlockFurnace.class, BlockDispenser.class })
public abstract class SelfTurningBlockMixin {

    @Inject(
        method = { "func_149954_e", "func_149930_e", "func_149938_m" },
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void create$keepFacing(World world, int x, int y, int z, CallbackInfo ci) {
        if (ModernBlock.isPlacingState()) ci.cancel();
    }
}
