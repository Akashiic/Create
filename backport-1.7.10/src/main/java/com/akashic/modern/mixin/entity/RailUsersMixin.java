package com.akashic.modern.mixin.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.item.ItemMinecart;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.block.LegacyRail;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Carrinhos, os itens deles e os trilhos do jogo aceitam os trilhos da camada. */
@Mixin(
    value = { EntityMinecart.class, EntityMinecartTNT.class, ItemMinecart.class, BlockRailBase.Rail.class },
    targets = "net.minecraft.item.ItemMinecart$1")
public abstract class RailUsersMixin {

    @WrapOperation(
        method = "*",
        require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockRailBase;func_150051_a(Lnet/minecraft/block/Block;)Z"))
    private boolean create$isRail(Block block, Operation<Boolean> original) {
        return LegacyRail.isModern(block) || original.call(block);
    }

    @WrapOperation(
        method = "*",
        require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockRailBase;func_150049_b_(Lnet/minecraft/world/World;III)Z"))
    private boolean create$isRailAt(World level, int x, int y, int z, Operation<Boolean> original) {
        return original.call(level, x, y, z) || LegacyRail.isModern(level.getBlock(x, y, z));
    }
}
