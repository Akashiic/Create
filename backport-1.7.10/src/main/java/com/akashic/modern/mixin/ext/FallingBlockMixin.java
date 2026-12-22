package com.akashic.modern.mixin.ext;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityFallingBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.FallingBlockExt;
import com.akashic.modern.world.level.block.state.BlockState;

/** Acrescenta {@link FallingBlockExt} à classe do jogo. */
@Mixin(EntityFallingBlock.class)
public abstract class FallingBlockMixin implements FallingBlockExt {

    @Shadow
    private Block field_145811_e;

    @Shadow
    public int field_145814_a;

    @Override
    public BlockState getBlockState() {
        return BlockState.of(field_145811_e, field_145814_a);
    }
}
