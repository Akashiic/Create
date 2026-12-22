package com.akashic.modern.sounds;

import java.util.Locale;

import net.minecraft.client.audio.SoundCategory;

public enum SoundSource {

    MASTER,
    MUSIC,
    RECORDS,
    WEATHER,
    BLOCKS,
    HOSTILE,
    NEUTRAL,
    PLAYERS,
    AMBIENT,
    VOICE;

    public String getName() {
        return switch (this) {
            case RECORDS -> "record";
            case BLOCKS -> "block";
            case PLAYERS -> "player";
            default -> name().toLowerCase(Locale.ROOT);
        };
    }

    public SoundCategory toLegacy() {
        return switch (this) {
            case MASTER, VOICE -> SoundCategory.MASTER;
            case MUSIC -> SoundCategory.MUSIC;
            case RECORDS -> SoundCategory.RECORDS;
            case WEATHER -> SoundCategory.WEATHER;
            case BLOCKS -> SoundCategory.BLOCKS;
            case HOSTILE -> SoundCategory.MOBS;
            case NEUTRAL -> SoundCategory.ANIMALS;
            case PLAYERS -> SoundCategory.PLAYERS;
            case AMBIENT -> SoundCategory.AMBIENT;
        };
    }
}
