package com.akashic.modern.world.entity;

public enum HumanoidArm {

    LEFT,
    RIGHT;

    public HumanoidArm getOpposite() {
        return this == LEFT ? RIGHT : LEFT;
    }
}
