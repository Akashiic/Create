package com.akashic.modern.world.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

/** Pontos de encaixe de um tipo de entidade, medidos a partir dos pés com ela olhando para o sul. */
public final class EntityAttachments {

    private final Map<EntityAttachment, List<Vec3>> points;

    private EntityAttachments(Map<EntityAttachment, List<Vec3>> points) {
        this.points = points;
    }

    public static EntityAttachments createDefault(float width, float height) {
        return builder().build(width, height);
    }

    public static Builder builder() {
        return new Builder();
    }

    public EntityAttachments scale(float x, float y, float z) {
        Map<EntityAttachment, List<Vec3>> scaled = new EnumMap<>(EntityAttachment.class);
        points.forEach(
            (kind, all) -> scaled.put(
                kind,
                all.stream()
                    .map(p -> p.multiply(x, y, z))
                    .toList()));
        return new EntityAttachments(scaled);
    }

    /** @return o ponto girado com a entidade, ou {@code null} se ela não tiver tantos */
    public Vec3 getNullable(EntityAttachment kind, int index, float yaw) {
        List<Vec3> all = points.get(kind);
        return index >= 0 && index < all.size() ? turn(all.get(index), yaw) : null;
    }

    public Vec3 get(EntityAttachment kind, int index, float yaw) {
        Vec3 point = getNullable(kind, index, yaw);
        if (point == null) throw new IllegalStateException("Sem ponto " + index + " do tipo " + kind);
        return point;
    }

    /** Como {@link #get}, mas quem passa do último ponto divide o último. */
    public Vec3 getClamped(EntityAttachment kind, int index, float yaw) {
        List<Vec3> all = points.get(kind);
        return turn(all.get(Mth.clamp(index, 0, all.size() - 1)), yaw);
    }

    private static Vec3 turn(Vec3 point, float yaw) {
        return point.yRot(-yaw * Mth.DEG_TO_RAD);
    }

    public static final class Builder {

        private final Map<EntityAttachment, List<Vec3>> points = new EnumMap<>(EntityAttachment.class);

        private Builder() {}

        public Builder attach(EntityAttachment kind, float x, float y, float z) {
            return attach(kind, new Vec3(x, y, z));
        }

        public Builder attach(EntityAttachment kind, Vec3 point) {
            points.computeIfAbsent(kind, k -> new ArrayList<>())
                .add(point);
            return this;
        }

        public EntityAttachments build(float width, float height) {
            Map<EntityAttachment, List<Vec3>> all = new EnumMap<>(EntityAttachment.class);
            for (EntityAttachment kind : EntityAttachment.values()) {
                List<Vec3> own = points.get(kind);
                all.put(kind, own != null ? List.copyOf(own) : kind.createFallbackPoints(width, height));
            }
            return new EntityAttachments(all);
        }
    }
}
