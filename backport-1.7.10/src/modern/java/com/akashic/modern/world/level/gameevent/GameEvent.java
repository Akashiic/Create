package com.akashic.modern.world.level.gameevent;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.world.level.block.state.BlockState;

/** Vibrações que os sensores de sculk escutam. O 1.7.10 não tem sculk, então ninguém as recebe. */
public record GameEvent(ResourceLocation name) {

    public static final GameEvent BLOCK_ACTIVATE = of("block_activate");
    public static final GameEvent BLOCK_CHANGE = of("block_change");
    public static final GameEvent BLOCK_CLOSE = of("block_close");
    public static final GameEvent BLOCK_DEACTIVATE = of("block_deactivate");
    public static final GameEvent BLOCK_DESTROY = of("block_destroy");
    public static final GameEvent BLOCK_OPEN = of("block_open");
    public static final GameEvent BLOCK_PLACE = of("block_place");
    public static final GameEvent ENTITY_INTERACT = of("entity_interact");
    public static final GameEvent ENTITY_PLACE = of("entity_place");
    public static final GameEvent FLUID_PICKUP = of("fluid_pickup");
    public static final GameEvent FLUID_PLACE = of("fluid_place");
    public static final GameEvent PROJECTILE_SHOOT = of("projectile_shoot");
    public static final GameEvent RESONATE_8 = of("resonate_8");
    public static final GameEvent RESONATE_15 = of("resonate_15");
    public static final GameEvent SHEAR = of("shear");

    private static GameEvent of(String name) {
        return new GameEvent(new ResourceLocation(name));
    }

    /** Quem causou a vibração e com que bloco. */
    public record Context(Entity sourceEntity, BlockState affectedState) {

        public static Context of(Entity source) {
            return new Context(source, null);
        }

        public static Context of(BlockState affected) {
            return new Context(null, affected);
        }

        public static Context of(Entity source, BlockState affected) {
            return new Context(source, affected);
        }
    }
}
