package com.akashic.modern.world.level.block;

import java.util.Optional;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.world.level.block.state.BlockState;

/** Bloco de onde um balde vazio tira alguma coisa. */
public interface BucketPickup {

    /** @return o balde cheio, ou a pilha vazia se não havia o que tirar */
    ItemStack pickupBlock(EntityPlayer player, World level, BlockPos pos, BlockState state);

    Optional<SoundEvent> getPickupSound();

    default Optional<SoundEvent> getPickupSound(BlockState state) {
        return getPickupSound();
    }
}
