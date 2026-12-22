package com.akashic.modern.world.entity;

import java.util.function.Predicate;

import com.akashic.modern.util.StringRepresentable;

/** Lugares do corpo em que uma mudança de atributo vale. */
public enum EquipmentSlotGroup implements StringRepresentable {

    ANY("any", slot -> true),
    MAINHAND("mainhand", EquipmentSlot.MAINHAND),
    OFFHAND("offhand", EquipmentSlot.OFFHAND),
    HAND("hand", slot -> slot.getType() == EquipmentSlot.Type.HAND),
    FEET("feet", EquipmentSlot.FEET),
    LEGS("legs", EquipmentSlot.LEGS),
    CHEST("chest", EquipmentSlot.CHEST),
    HEAD("head", EquipmentSlot.HEAD),
    ARMOR("armor", EquipmentSlot::isArmor),
    BODY("body", slot -> false);

    public static final EnumCodec<EquipmentSlotGroup> CODEC = StringRepresentable
        .fromEnum(EquipmentSlotGroup::values);

    private final String name;
    private final Predicate<EquipmentSlot> slots;

    EquipmentSlotGroup(String name, EquipmentSlot slot) {
        this(name, s -> s == slot);
    }

    EquipmentSlotGroup(String name, Predicate<EquipmentSlot> slots) {
        this.name = name;
        this.slots = slots;
    }

    public static EquipmentSlotGroup bySlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> MAINHAND;
            case OFFHAND -> OFFHAND;
            case FEET -> FEET;
            case LEGS -> LEGS;
            case CHEST -> CHEST;
            case HEAD -> HEAD;
        };
    }

    public boolean test(EquipmentSlot slot) {
        return slots.test(slot);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
