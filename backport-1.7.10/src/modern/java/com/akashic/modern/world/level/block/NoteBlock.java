package com.akashic.modern.world.level.block;

import net.minecraft.block.material.Material;
import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Bloco musical. No jogo moderno a nota e o instrumento são propriedades; no 1.7.10 a nota fica na entidade de bloco e o
 * instrumento sai do material do bloco de baixo na hora de tocar.
 */
public interface NoteBlock {

    /** @param blockEntity os dados salvos do bloco, ou {@code null} */
    static int note(NBTTagCompound blockEntity) {
        return blockEntity == null ? 0 : Math.max(0, Math.min(24, blockEntity.getByte("note")));
    }

    /** @param below o bloco de baixo, ou {@code null} se não se sabe qual é */
    static SoundEvent instrument(BlockState below) {
        Material material = below == null ? Material.air : below.getMaterial();
        if (material == Material.rock) return SoundEvents.NOTE_BLOCK_BASEDRUM;
        if (material == Material.sand) return SoundEvents.NOTE_BLOCK_SNARE;
        if (material == Material.glass) return SoundEvents.NOTE_BLOCK_HAT;
        if (material == Material.wood) return SoundEvents.NOTE_BLOCK_BASS;
        return SoundEvents.NOTE_BLOCK_HARP;
    }
}
