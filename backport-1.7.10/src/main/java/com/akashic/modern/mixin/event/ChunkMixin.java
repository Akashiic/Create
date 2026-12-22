package com.akashic.modern.mixin.event;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.capabilities.CapabilityListeners;
import com.akashic.modern.neoforge.common.world.AuxiliaryLightManager;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

/** Avisa quando o bloco ou a entidade de bloco de um lugar muda, o que faz as capabilities e a luz dele não valerem. */
@Mixin(Chunk.class)
public abstract class ChunkMixin implements AuxiliaryLightManager.Holder {

    @Shadow
    public World worldObj;
    @Shadow
    @Final
    public int xPosition;
    @Shadow
    @Final
    public int zPosition;

    @Shadow
    public abstract Block getBlock(int x, int y, int z);

    @Unique
    private AuxiliaryLightManager create$light;

    @Override
    public AuxiliaryLightManager port$auxiliaryLight() {
        if (create$light == null) create$light = new AuxiliaryLightManager((Chunk) (Object) this);
        return create$light;
    }

    @Inject(method = "func_150807_a", at = @At("HEAD"))
    private void create$rememberBlock(int x, int y, int z, Block block, int meta, CallbackInfoReturnable<Boolean> cir,
        @Share("old") LocalRef<Block> old) {
        old.set(getBlock(x, y, z));
    }

    @Inject(method = "func_150807_a", at = @At("RETURN"))
    private void create$blockChanged(int x, int y, int z, Block block, int meta, CallbackInfoReturnable<Boolean> cir,
        @Share("old") LocalRef<Block> old) {
        if (!cir.getReturnValueZ() || old.get() == block) return;
        if (create$light != null) create$light.forget((xPosition << 4) + x, y, (zPosition << 4) + z);
        create$invalidate(x, y, z);
    }

    @Inject(method = "func_150812_a", at = @At("RETURN"))
    private void create$blockEntityAdded(int x, int y, int z, TileEntity be, CallbackInfo ci) {
        create$invalidate(x, y, z);
    }

    @Inject(method = "removeTileEntity", at = @At("RETURN"))
    private void create$blockEntityRemoved(int x, int y, int z, CallbackInfo ci) {
        create$invalidate(x, y, z);
    }

    @Unique
    private void create$invalidate(int x, int y, int z) {
        CapabilityListeners.invalidate(worldObj, new BlockPos((xPosition << 4) + x, y, (zPosition << 4) + z));
    }
}
