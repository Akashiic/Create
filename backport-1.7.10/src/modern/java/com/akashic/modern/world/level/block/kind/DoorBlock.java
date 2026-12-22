package com.akashic.modern.world.level.block.kind;

import net.minecraft.block.BlockDoor;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Papel de porta: vale para a da camada e para a do 1.7.10, que não herda dela. */
public interface DoorBlock {

    /** Só chega a ser chamado nas portas do 1.7.10; a da camada tem o seu. */
    default void setOpen(Entity entity, World level, BlockState state, BlockPos pos, boolean open) {
        // As duas metades mudam juntas, e o som sai do próprio bloco.
        ((BlockDoor) this).func_150014_a(level, pos.getX(), pos.getY(), pos.getZ(), open);
    }
}
