package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.Entity;

import com.akashic.modern.core.SectionPos;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.Pose;

/** Acontecimento de uma entidade. */
public abstract class EntityEvent extends Event {

    private final Entity entity;

    public EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    /** No fim do construtor de {@link Entity}. Os campos das subclasses ainda não existem. */
    public static class EntityConstructing extends EntityEvent {

        public EntityConstructing(Entity entity) {
            super(entity);
        }
    }

    /** A entidade passou para outra seção de 16 blocos de lado. Não dispara quando ela entra no mundo. */
    public static class EnteringSection extends EntityEvent {

        private final long packedOldPos;
        private final long packedNewPos;

        public EnteringSection(Entity entity, long packedOldPos, long packedNewPos) {
            super(entity);
            this.packedOldPos = packedOldPos;
            this.packedNewPos = packedNewPos;
        }

        public long getPackedOldPos() {
            return packedOldPos;
        }

        public long getPackedNewPos() {
            return packedNewPos;
        }

        public SectionPos getOldPos() {
            return SectionPos.of(packedOldPos);
        }

        public SectionPos getNewPos() {
            return SectionPos.of(packedNewPos);
        }

        /** @return se a mudança foi para outro chunk, e não só para cima ou para baixo */
        public boolean didChunkChange() {
            return SectionPos.x(packedOldPos) != SectionPos.x(packedNewPos)
                || SectionPos.z(packedOldPos) != SectionPos.z(packedNewPos);
        }
    }

    /** O tamanho da entidade foi calculado de novo, e um ouvinte pode trocar o resultado. */
    public static class Size extends EntityEvent {

        private final Pose pose;
        private final EntityDimensions oldSize;
        private EntityDimensions newSize;

        public Size(Entity entity, Pose pose, EntityDimensions size) {
            this(entity, pose, size, size);
        }

        public Size(Entity entity, Pose pose, EntityDimensions oldSize, EntityDimensions newSize) {
            super(entity);
            this.pose = pose;
            this.oldSize = oldSize;
            this.newSize = newSize;
        }

        public Pose getPose() {
            return pose;
        }

        public EntityDimensions getOldSize() {
            return oldSize;
        }

        public EntityDimensions getNewSize() {
            return newSize;
        }

        public void setNewSize(EntityDimensions size) {
            newSize = size;
        }
    }
}
