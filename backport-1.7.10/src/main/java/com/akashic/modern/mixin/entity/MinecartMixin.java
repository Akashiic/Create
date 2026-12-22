package com.akashic.modern.mixin.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityMinecart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.block.LegacyRail;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Faz os carrinhos andarem nos trilhos da camada. */
@Mixin(EntityMinecart.class)
public abstract class MinecartMixin {

    @ModifyExpressionValue(
        method = { "onUpdate", "func_70489_a", "func_70495_a" },
        // O último só existe no cliente.
        require = 2,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block create$modernRail(Block block) {
        return LegacyRail.view(block);
    }
}
