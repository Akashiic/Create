package com.akashic.modern.neoforge.common;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;

/** Planta que só ela sabe onde pode ser plantada e como. */
public interface SpecialPlantable {

    /** @param direction lado a que a planta se prende; {@code null} se tanto faz */
    boolean canPlacePlantAtPosition(ItemStack itemStack, World level, BlockPos pos, @Nullable Direction direction);

    void spawnPlantAtPosition(ItemStack itemStack, World level, BlockPos pos, @Nullable Direction direction);
}
