package com.akashic.modern.mixin;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Segura os avisos de vizinho enquanto uma estrutura é posta; ela avisa todo mundo no fim. */
@Mixin(World.class)
public abstract class StructurePlacingMixin {

    @Inject(method = "notifyBlockOfNeighborChange", at = @At("HEAD"), cancellable = true)
    private void create$waitForStructure(int x, int y, int z, Block block, CallbackInfo ci) {
        if (StructureTemplate.isPlacing()) ci.cancel();
    }
}
