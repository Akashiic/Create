package com.akashic.modern.mixin.ext;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.EntityExt;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Acrescenta {@link EntityExt} à classe do jogo e guarda o que ela precisa lembrar. */
@Mixin(Entity.class)
public abstract class EntityMixin implements EntityExt {

    @Shadow
    private int fire;

    @Shadow
    protected UUID entityUniqueID;

    @Shadow
    public double motionX;

    @Shadow
    public double motionY;

    @Shadow
    public double motionZ;

    @Shadow
    public float fallDistance;

    @Shadow
    private boolean invulnerable;

    @Shadow
    protected abstract void fall(float distance);

    @Unique
    private int create$boardingCooldown;

    @Unique
    private NBTTagList create$savedPassengers;

    @Unique
    private boolean create$silent;

    @Unique
    private boolean create$noGravity;

    /** Freio do bloco em que a entidade está presa, válido só para o próximo movimento. */
    @Unique
    private Vec3 create$stuck;

    @Override
    public int getRemainingFireTicks() {
        return fire;
    }

    @Override
    public void setRemainingFireTicks(int ticks) {
        fire = ticks;
    }

    @Override
    public void setUUID(UUID id) {
        entityUniqueID = id;
    }

    @Override
    public void setInvulnerable(boolean value) {
        invulnerable = value;
    }

    /** O 1.7.10 desconta três blocos da queda; o multiplicador só vale para o que passa disso. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        fall(multiplier == 1 ? distance : Math.min(distance, 3) + Math.max(distance - 3, 0) * multiplier);
        return distance > 3 && multiplier > 0;
    }

    @Override
    public NBTTagList port$savedPassengers() {
        return create$savedPassengers;
    }

    @Override
    public void port$setSavedPassengers(NBTTagList saved) {
        create$savedPassengers = saved;
    }

    @Override
    public int port$boardingCooldown() {
        return create$boardingCooldown;
    }

    @Override
    public void port$setBoardingCooldown(int ticks) {
        create$boardingCooldown = ticks;
    }

    @Override
    public boolean isSilent() {
        return create$silent;
    }

    @Override
    public void setSilent(boolean silent) {
        create$silent = silent;
    }

    @Override
    public boolean isNoGravity() {
        return create$noGravity;
    }

    @Override
    public void setNoGravity(boolean value) {
        create$noGravity = value;
    }

    @Shadow
    protected abstract void fall(float distance);

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        Entity self = (Entity) (Object) this;
        float before = self instanceof EntityLivingBase living ? living.getHealth() : 0;
        fall(distance > 3 ? 3 + (distance - 3) * multiplier : distance);
        return self instanceof EntityLivingBase living && living.getHealth() < before;
    }

    /** Nos blocos do port, quem decide se a queda machuca é o bloco. */
    @WrapOperation(
        method = "updateFallState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;fall(F)V"))
    private void create$landOn(Entity self, float distance, Operation<Void> original) {
        BlockPos pos = self.getOnPosLegacy();
        BlockState state = self.worldObj.getBlockState(pos);
        if (state.getBlock() instanceof ModernBlock block) block.fallOn(self.worldObj, state, pos, self, distance);
        else original.call(self, distance);
    }

    /** O segundo zero é o de quem bateu no chão ou no teto; o primeiro é o da teia. */
    @WrapOperation(
        method = "moveEntity",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;motionY:D",
            opcode = Opcodes.PUTFIELD,
            ordinal = 1))
    private void create$bounce(Entity self, double zero, Operation<Void> original) {
        if (self.worldObj.getBlockState(self.getOnPosLegacy())
            .getBlock() instanceof ModernBlock block) block.updateEntityAfterFallOn(self.worldObj, self);
        else original.call(self, zero);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 speed) {
        fallDistance = 0;
        create$stuck = speed;
    }

    @Inject(method = "onEntityUpdate", at = @At("HEAD"))
    private void create$countDown(CallbackInfo ci) {
        if (create$boardingCooldown > 0 && ((Entity) (Object) this).ridingEntity == null) create$boardingCooldown--;
    }

    @Inject(method = "playSound", at = @At("HEAD"), cancellable = true)
    private void create$silence(String name, float volume, float pitch, CallbackInfo ci) {
        if (create$silent) ci.cancel();
    }

    @WrapMethod(method = "moveEntity")
    private void create$slowDown(double x, double y, double z, Operation<Void> original) {
        Vec3 stuck = create$stuck;
        if (stuck == null || ((Entity) (Object) this).noClip) {
            original.call(x, y, z);
            return;
        }
        create$stuck = null;
        motionX = motionY = motionZ = 0;
        original.call(x * stuck.x, y * stuck.y, z * stuck.z);
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"))
    private void create$write(NBTTagCompound tag, CallbackInfo ci) {
        if (create$silent) tag.setBoolean("Silent", true);
        if (create$noGravity) tag.setBoolean("NoGravity", true);
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"))
    private void create$read(NBTTagCompound tag, CallbackInfo ci) {
        create$silent = tag.getBoolean("Silent");
        create$noGravity = tag.getBoolean("NoGravity");
    }
}
