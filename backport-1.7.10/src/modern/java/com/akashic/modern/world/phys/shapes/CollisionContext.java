package com.akashic.modern.world.phys.shapes;

import net.minecraft.entity.Entity;

/** Quem está colidindo. {@code entity} é nulo quando não há ninguém (contorno, consultas de forma). */
public record CollisionContext(Entity entity) {

    /** Mesmo que {@link #entity}, com o nome do jogo moderno. */
    public Entity getEntity() {
        return entity;
    }

    private static final CollisionContext EMPTY = new CollisionContext(null);

    public static CollisionContext empty() {
        return EMPTY;
    }

    public static CollisionContext of(Entity entity) {
        return entity == null ? EMPTY : new CollisionContext(entity);
    }

    public boolean isDescending() {
        return entity != null && entity.isSneaking();
    }

    /** Verdadeiro se a entidade está inteira acima do topo de {@code shape} na posição dada. */
    public boolean isAbove(VoxelShape shape, com.akashic.modern.core.BlockPos pos, boolean fallback) {
        return entity == null ? fallback
            : entity.boundingBox.minY > pos.getY() + shape.max(com.akashic.modern.core.Direction.Axis.Y) - 1.0E-5;
    }
}
