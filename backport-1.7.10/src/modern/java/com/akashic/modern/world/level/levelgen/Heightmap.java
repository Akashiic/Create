package com.akashic.modern.world.level.levelgen;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Alturas da superfície. O 1.7.10 não as guarda, então são procuradas de cima para baixo na hora. */
public final class Heightmap {

    private Heightmap() {}

    public enum Types {

        WORLD_SURFACE_WG,
        WORLD_SURFACE,
        OCEAN_FLOOR_WG,
        OCEAN_FLOOR,
        MOTION_BLOCKING,
        MOTION_BLOCKING_NO_LEAVES;

        /** Diz se o bloco conta como superfície. */
        public boolean isOpaque(Block block) {
            Material material = block.getMaterial();
            return switch (this) {
                case WORLD_SURFACE_WG, WORLD_SURFACE -> material != Material.air;
                case OCEAN_FLOOR_WG, OCEAN_FLOOR -> material.blocksMovement();
                case MOTION_BLOCKING -> material.blocksMovement() || material.isLiquid();
                case MOTION_BLOCKING_NO_LEAVES -> (material.blocksMovement() || material.isLiquid())
                    && material != Material.leaves;
            };
        }
    }
}
