package com.akashic.modern.world.entity;

import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/** Tamanho de uma entidade. O fixo ignora {@link #scale}, que serve para filhotes. */
public record EntityDimensions(float width, float height, float eyeHeight, EntityAttachments attachments,
    boolean fixed) {

    /** Fração da altura em que ficam os olhos de quem não diz outra coisa. */
    private static final float DEFAULT_EYES = 0.85F;

    public static EntityDimensions scalable(float width, float height) {
        return of(width, height, false);
    }

    public static EntityDimensions fixed(float width, float height) {
        return of(width, height, true);
    }

    private static EntityDimensions of(float width, float height, boolean fixed) {
        return new EntityDimensions(
            width,
            height,
            height * DEFAULT_EYES,
            EntityAttachments.createDefault(width, height),
            fixed);
    }

    public AABB makeBoundingBox(Vec3 feet) {
        return makeBoundingBox(feet.x, feet.y, feet.z);
    }

    public AABB makeBoundingBox(double x, double y, double z) {
        float half = width / 2;
        return new AABB(x - half, y, z - half, x + half, y + height, z + half);
    }

    public EntityDimensions scale(float factor) {
        return scale(factor, factor);
    }

    public EntityDimensions scale(float horizontal, float vertical) {
        if (fixed || horizontal == 1 && vertical == 1) return this;
        return new EntityDimensions(
            width * horizontal,
            height * vertical,
            eyeHeight * vertical,
            attachments.scale(horizontal, vertical, horizontal),
            false);
    }

    public EntityDimensions withEyeHeight(float eyes) {
        return new EntityDimensions(width, height, eyes, attachments, fixed);
    }

    public EntityDimensions withAttachments(EntityAttachments.Builder builder) {
        return new EntityDimensions(width, height, eyeHeight, builder.build(width, height), fixed);
    }
}
