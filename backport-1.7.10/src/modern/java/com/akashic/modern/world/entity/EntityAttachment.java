package com.akashic.modern.world.entity;

import java.util.List;

import com.akashic.modern.world.phys.Vec3;

/** Tipos de ponto em que uma entidade se prende a outra. */
public enum EntityAttachment {

    /** Onde fica quem monta nela. */
    PASSENGER(1),
    /** Ponto dela que encosta no veículo. */
    VEHICLE(0),
    NAME_TAG(1),
    WARDEN_CHEST(0.5F);

    private final float height;

    EntityAttachment(float height) {
        this.height = height;
    }

    /** Ponto de quem não declarou nenhum deste tipo. */
    public List<Vec3> createFallbackPoints(float width, float height) {
        return List.of(new Vec3(0, height * this.height, 0));
    }
}
