package com.akashic.modern.world.item;

import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.world.entity.EquipmentSlot;

/**
 * Guarda {@link Type} fora de ArmorItem, para que {@link ArmorMaterial} o conheça sem depender dela. ArmorItem implementa
 * esta interface, e assim {@code ArmorItem.Type} continua valendo.
 */
public interface ArmorSlots {

    /** Peças de armadura, na ordem do jogo moderno. {@link #BODY} é a dos animais, que o 1.7.10 não veste em itens. */
    enum Type implements StringRepresentable {

        HELMET(EquipmentSlot.HEAD, 11, "helmet"),
        CHESTPLATE(EquipmentSlot.CHEST, 16, "chestplate"),
        LEGGINGS(EquipmentSlot.LEGS, 15, "leggings"),
        BOOTS(EquipmentSlot.FEET, 13, "boots"),
        BODY(null, 16, "body");

        public static final EnumCodec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final EquipmentSlot slot;
        private final int durability;
        private final String name;

        Type(EquipmentSlot slot, int durability, String name) {
            this.slot = slot;
            this.durability = durability;
            this.name = name;
        }

        public int getDurability(int factor) {
            return durability * factor;
        }

        /** @return {@code null} para {@link #BODY} */
        public EquipmentSlot getSlot() {
            return slot;
        }

        public String getName() {
            return name;
        }

        public boolean hasTrims() {
            return this != BODY;
        }

        /** Número da peça em {@code ItemArmor.armorType}: 0 é o capacete e 3, as botas. */
        public int getLegacyType() {
            if (this == BODY) throw new IllegalStateException("O 1.7.10 não tem armadura de animal em item vestível");
            return ordinal();
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
