package com.akashic.modern.client;

/** Pessoa da câmera, na ordem de {@code GameSettings.thirdPersonView}. */
public enum CameraType {

    FIRST_PERSON,
    THIRD_PERSON_BACK,
    THIRD_PERSON_FRONT;

    private static final CameraType[] VALUES = values();

    public static CameraType byLegacy(int thirdPersonView) {
        return VALUES[Math.floorMod(thirdPersonView, VALUES.length)];
    }

    public boolean isFirstPerson() {
        return this == FIRST_PERSON;
    }

    public boolean isMirrored() {
        return this == THIRD_PERSON_FRONT;
    }

    public CameraType cycle() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }
}
