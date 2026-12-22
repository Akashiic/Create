package com.akashic.modern.world.entity;

import com.akashic.modern.util.StringRepresentable;

/** Lugar em que um item é vestido ou segurado. {@link #getLegacyIndex} é o número usado pelo 1.7.10. */
public enum EquipmentSlot implements StringRepresentable {

    MAINHAND(Type.HAND, 0, "mainhand", 0),
    OFFHAND(Type.HAND, 1, "offhand", -1),
    FEET(Type.HUMANOID_ARMOR, 0, "feet", 1),
    LEGS(Type.HUMANOID_ARMOR, 1, "legs", 2),
    CHEST(Type.HUMANOID_ARMOR, 2, "chest", 3),
    HEAD(Type.HUMANOID_ARMOR, 3, "head", 4);

    public static final EnumCodec<EquipmentSlot> CODEC = StringRepresentable.fromEnum(EquipmentSlot::values);

    private final Type type;
    private final int index;
    private final String name;
    private final int legacyIndex;

    EquipmentSlot(Type type, int index, String name, int legacyIndex) {
        this.type = type;
        this.index = index;
        this.name = name;
        this.legacyIndex = legacyIndex;
    }

    public Type getType() {
        return type;
    }

    public int getIndex() {
        return index;
    }

    public int getIndex(int base) {
        return base + index;
    }

    /** Índice de {@code EntityLivingBase.getEquipmentInSlot}; -1 para a mão secundária, que o 1.7.10 não tem. */
    public int getLegacyIndex() {
        return legacyIndex;
    }

    public boolean isArmor() {
        return type == Type.HUMANOID_ARMOR;
    }

    public String getName() {
        return name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public enum Type {
        HAND,
        HUMANOID_ARMOR,
        ANIMAL_ARMOR
    }
}
