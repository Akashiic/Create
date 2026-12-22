package com.akashic.modern.mixin.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.ext.FireworkRocketExt;

/** Faz o foguete atirado de lado seguir reto. O dado sincronizado leva isso ao cliente, que também calcula o voo. */
@Mixin(EntityFireworkRocket.class)
public abstract class FireworkRocketMixin extends Entity implements FireworkRocketExt {

    @Unique
    private static final int modern$ANGLED = 9;

    private FireworkRocketMixin(World world) {
        super(world);
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void modern$defineAngle(CallbackInfo ci) {
        dataWatcher.addObject(modern$ANGLED, (byte) 0);
    }

    @Override
    public void setShotAtAngle() {
        dataWatcher.updateObject(modern$ANGLED, (byte) 1);
    }

    @Override
    public boolean isShotAtAngle() {
        return dataWatcher.getWatchableObjectByte(modern$ANGLED) != 0;
    }

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 1.15))
    private double modern$keepSpeed(double acceleration) {
        return isShotAtAngle() ? 1 : acceleration;
    }

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.04))
    private double modern$keepHeight(double lift) {
        return isShotAtAngle() ? 0 : lift;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void modern$saveAngle(NBTTagCompound tag, CallbackInfo ci) {
        tag.setBoolean("ShotAtAngle", isShotAtAngle());
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void modern$loadAngle(NBTTagCompound tag, CallbackInfo ci) {
        if (tag.getBoolean("ShotAtAngle")) setShotAtAngle();
    }
}
