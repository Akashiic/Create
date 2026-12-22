package com.akashic.modern.world.entity.animal;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.syncher.EntityDataAccessor;
import com.akashic.modern.network.syncher.EntityDataSerializers;
import com.akashic.modern.network.syncher.SynchedEntityData;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.entity.ModernLivingEntity;
import com.akashic.modern.world.item.ItemStacks;

/**
 * O papagaio que apresenta as cenas do Ponder. Só serve de boneco: não nasce no mundo nem pensa, e quem mexe nele é a
 * cena.
 */
public class Parrot extends ModernLivingEntity {

    /** Cor das penas, na ordem em que o jogo moderno as grava. */
    public enum Variant {

        RED_BLUE("red_blue"),
        BLUE("blue"),
        GREEN("green"),
        YELLOW_BLUE("yellow_blue"),
        GRAY("gray");

        private final String name;

        Variant(String name) {
            this.name = name;
        }

        public int getId() {
            return ordinal();
        }

        public String getSerializedName() {
            return name;
        }

        public static Variant byId(int id) {
            Variant[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, id))];
        }
    }

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData
        .defineId(Parrot.class, EntityDataSerializers.INT);

    /** Posição das asas no bater, e o mesmo no tick anterior. */
    public float flap;
    public float oFlap;
    /** O quanto as asas abrem a cada batida, e o mesmo no tick anterior. */
    public float flapSpeed;
    public float oFlapSpeed;

    private boolean dancing;

    public Parrot(EntityType<? extends Parrot> type, World level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VARIANT, 0);
    }

    public Variant getVariant() {
        return Variant.byId(entityData.get(VARIANT));
    }

    public void setVariant(Variant variant) {
        entityData.set(VARIANT, variant.getId());
    }

    /** Uma vitrola perto começou ou parou de tocar. */
    public void setRecordPlayingNearby(BlockPos jukebox, boolean playing) {
        dancing = playing;
    }

    public boolean isPartyParrot() {
        return dancing;
    }

    public boolean isFlying() {
        return !onGround;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStacks.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {}

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}
