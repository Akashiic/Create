package com.akashic.modern.mixin.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntityPiston;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.material.PushReaction;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Deixa uma entidade não ser empurrada por pistões. */
@Mixin(TileEntityPiston.class)
public abstract class PistonMixin {

    @ModifyExpressionValue(
        method = "func_145863_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
    private List<Entity> create$onlyPushable(List<Entity> touched) {
        touched.removeIf(e -> e.getPistonPushReaction() == PushReaction.IGNORE);
        return touched;
    }
}
