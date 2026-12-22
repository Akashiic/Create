package com.akashic.modern.mixin.ext;

import net.minecraft.entity.item.EntityMinecartFurnace;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.MinecartFurnaceExt;

/** Acrescenta {@link MinecartFurnaceExt} à classe do jogo. */
@Mixin(EntityMinecartFurnace.class)
public abstract class MinecartFurnaceMixin implements MinecartFurnaceExt {

    @Shadow
    private int fuel;

    @Override
    public int create$getFuel() {
        return fuel;
    }

    @Override
    public void create$setFuel(int ticks) {
        fuel = ticks;
    }
}
