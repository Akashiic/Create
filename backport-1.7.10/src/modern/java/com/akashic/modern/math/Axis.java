package com.akashic.modern.math;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Cria giros em torno de um eixo. */
@FunctionalInterface
public interface Axis {

    Axis XN = angle -> new Quaternionf().rotationX(-angle);
    Axis XP = angle -> new Quaternionf().rotationX(angle);
    Axis YN = angle -> new Quaternionf().rotationY(-angle);
    Axis YP = angle -> new Quaternionf().rotationY(angle);
    Axis ZN = angle -> new Quaternionf().rotationZ(-angle);
    Axis ZP = angle -> new Quaternionf().rotationZ(angle);

    static Axis of(Vector3f axis) {
        return angle -> new Quaternionf().rotationAxis(angle, axis);
    }

    Quaternionf rotation(float radians);

    default Quaternionf rotationDegrees(float degrees) {
        return rotation(degrees * (float) (Math.PI / 180));
    }
}
