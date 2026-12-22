// Escrito à mão: a camada já guarda a caixa de desenho, com os mesmos métodos.
package com.simibubi.create.foundation.blockEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

public abstract class CachedRenderBBBlockEntity extends SyncedBlockEntity {

    public CachedRenderBBBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
