package com.akashic.modern.client.resources.sounds;

import java.util.Random;

import net.minecraft.client.audio.ISound;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.sounds.SoundListener;
import com.akashic.modern.client.sounds.SoundManager;
import com.akashic.modern.client.sounds.WeighedSoundEvents;
import com.akashic.modern.sounds.SoundSource;

/**
 * Um som tocando ou por tocar. O motor do 1.7.10 multiplica o volume e o tom daqui pelos do arquivo sorteado, então
 * quem implementa devolve só os seus.
 */
public interface SoundInstance extends ISound {

    ResourceLocation getLocation();

    /** Sorteia o arquivo. {@code null} se o som não existe. */
    WeighedSoundEvents resolve(SoundManager manager);

    /** O arquivo sorteado por {@link #resolve}. */
    Sound getSound();

    SoundSource getSource();

    boolean isLooping();

    /** Se a posição é contada a partir do ouvinte. */
    boolean isRelative();

    int getDelay();

    double getX();

    double getY();

    double getZ();

    Attenuation getAttenuation();

    default boolean canStartSilent() {
        return false;
    }

    default boolean canPlaySound() {
        return true;
    }

    static Random createUnseededRandom() {
        return new Random();
    }

    @Override
    default ResourceLocation getPositionedSoundLocation() {
        return getLocation();
    }

    @Override
    default boolean canRepeat() {
        return isLooping();
    }

    @Override
    default int getRepeatDelay() {
        return getDelay();
    }

    @Override
    default float getXPosF() {
        return (float) getX() + (isRelative() ? SoundListener.x : 0);
    }

    @Override
    default float getYPosF() {
        return (float) getY() + (isRelative() ? SoundListener.y : 0);
    }

    @Override
    default float getZPosF() {
        return (float) getZ() + (isRelative() ? SoundListener.z : 0);
    }

    @Override
    default AttenuationType getAttenuationType() {
        return getAttenuation() == Attenuation.LINEAR ? AttenuationType.LINEAR : AttenuationType.NONE;
    }

    enum Attenuation {
        NONE,
        LINEAR
    }
}
