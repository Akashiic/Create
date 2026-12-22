package com.akashic.modern.mixin.ext;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.ext.MobExt;

/** Acrescenta {@link MobExt} à classe do jogo e a opção de não pensar. */
@Mixin(EntityLiving.class)
public abstract class MobMixin extends EntityLivingBase implements MobExt {

    @Unique
    private boolean create$noAi;

    private MobMixin(World level) {
        super(level);
    }

    @Override
    public boolean isNoAi() {
        return create$noAi;
    }

    @Override
    public void setNoAi(boolean value) {
        create$noAi = value;
    }

    @Override
    public boolean port$usesTasks() {
        return isAIEnabled();
    }

    /** É esta pergunta que decide se a criatura pensa neste lado. */
    @Override
    public boolean isClientWorld() {
        return super.isClientWorld() && !create$noAi;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!create$noAi) super.moveEntityWithHeading(strafe, forward);
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void create$write(NBTTagCompound tag, CallbackInfo ci) {
        if (create$noAi) tag.setBoolean("NoAI", true);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void create$read(NBTTagCompound tag, CallbackInfo ci) {
        create$noAi = tag.getBoolean("NoAI");
    }
}
