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

import com.akashic.modern.ext.FireworkExt;

/** Acrescenta {@link FireworkExt} à classe do jogo. */
@Mixin(EntityFireworkRocket.class)
public abstract class FireworkMixin extends Entity implements FireworkExt {

    /** O jogo usa a posição 8, e o Et Futurum a 9. */
    @Unique
    private static final int create$SHOT_AT_ANGLE = 10;

    private FireworkMixin(World level) {
        super(level);
    }

    @Inject(method = "entityInit", at = @At("RETURN"))
    private void create$define(CallbackInfo ci) {
        dataWatcher.addObject(create$SHOT_AT_ANGLE, (byte) 0);
    }

    @Override
    public boolean isShotAtAngle() {
        return dataWatcher.getWatchableObjectByte(create$SHOT_AT_ANGLE) != 0;
    }

    @Override
    public void setShotAtAngle(boolean value) {
        dataWatcher.updateObject(create$SHOT_AT_ANGLE, (byte) (value ? 1 : 0));
    }

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 1.15))
    private double create$keepSpeed(double boost) {
        return isShotAtAngle() ? 1 : boost;
    }

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.04))
    private double create$keepHeight(double lift) {
        return isShotAtAngle() ? 0 : lift;
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void create$write(NBTTagCompound tag, CallbackInfo ci) {
        if (isShotAtAngle()) tag.setBoolean("ShotAtAngle", true);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void create$read(NBTTagCompound tag, CallbackInfo ci) {
        setShotAtAngle(tag.getBoolean("ShotAtAngle"));
    }
}
