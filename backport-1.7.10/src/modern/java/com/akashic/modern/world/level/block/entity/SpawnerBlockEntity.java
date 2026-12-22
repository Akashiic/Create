package com.akashic.modern.world.level.block.entity;

import net.minecraft.tileentity.TileEntityMobSpawner;

import com.akashic.modern.world.level.BaseSpawner;

/** O gerador de criaturas do 1.7.10. */
public interface SpawnerBlockEntity {

    default BaseSpawner getSpawner() {
        return new BaseSpawner(((TileEntityMobSpawner) this).func_145881_a());
    }
}
