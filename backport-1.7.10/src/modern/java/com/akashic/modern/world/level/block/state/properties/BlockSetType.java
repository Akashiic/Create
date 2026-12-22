package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import net.minecraft.block.Block;

/** Sons e regras comuns de uma família de blocos (porta, alçapão, botão, placa). */
public record BlockSetType(String name, boolean canOpenByHand, boolean canOpenByWindCharge,
    boolean canButtonBeActivatedByArrows, PressurePlateSensitivity pressurePlateSensitivity, Block.SoundType soundType,
    SoundEvent doorClose, SoundEvent doorOpen, SoundEvent trapdoorClose, SoundEvent trapdoorOpen,
    SoundEvent pressurePlateClickOff, SoundEvent pressurePlateClickOn, SoundEvent buttonClickOff,
    SoundEvent buttonClickOn) {

    public static final BlockSetType IRON = new BlockSetType(
        "iron",
        false,
        false,
        false,
        PressurePlateSensitivity.EVERYTHING,
        Block.soundTypeMetal,
        SoundEvents.IRON_DOOR_CLOSE,
        SoundEvents.IRON_DOOR_OPEN,
        SoundEvents.IRON_TRAPDOOR_CLOSE,
        SoundEvents.IRON_TRAPDOOR_OPEN,
        SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
        SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.STONE_BUTTON_CLICK_OFF,
        SoundEvents.STONE_BUTTON_CLICK_ON);
    public static final BlockSetType OAK = new BlockSetType(
        "oak",
        true,
        true,
        true,
        PressurePlateSensitivity.EVERYTHING,
        Block.soundTypeWood,
        SoundEvents.WOODEN_DOOR_CLOSE,
        SoundEvents.WOODEN_DOOR_OPEN,
        SoundEvents.WOODEN_TRAPDOOR_CLOSE,
        SoundEvents.WOODEN_TRAPDOOR_OPEN,
        SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
        SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.WOODEN_BUTTON_CLICK_OFF,
        SoundEvents.WOODEN_BUTTON_CLICK_ON);

    public enum PressurePlateSensitivity {
        EVERYTHING,
        MOBS
    }
}
