package com.akashic.modern.client.resources.sounds;

import java.util.Random;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.sounds.SoundManager;
import com.akashic.modern.client.sounds.WeighedSoundEvents;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;

/** O que todo som tem em comum. Os campos são os que as classes filhas mudam. */
public abstract class AbstractSoundInstance implements SoundInstance {

    protected final ResourceLocation location;
    protected final SoundSource source;
    protected Sound sound = Sound.EMPTY;
    protected float volume = 1;
    protected float pitch = 1;
    protected double x;
    protected double y;
    protected double z;
    protected boolean looping;
    /** Ticks entre uma repetição e a outra. */
    protected int delay;
    protected Attenuation attenuation = Attenuation.LINEAR;
    protected boolean relative;
    protected Random random;

    protected AbstractSoundInstance(SoundEvent event, SoundSource source, Random random) {
        this(event.getLocation(), source, random);
    }

    protected AbstractSoundInstance(ResourceLocation location, SoundSource source, Random random) {
        this.location = location;
        this.source = source;
        this.random = random;
    }

    @Override
    public ResourceLocation getLocation() {
        return location;
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = manager.getSoundEvent(location);
        sound = events == null ? Sound.EMPTY : events.getSound(random);
        return events;
    }

    @Override
    public Sound getSound() {
        return sound;
    }

    @Override
    public SoundSource getSource() {
        return source;
    }

    @Override
    public boolean isLooping() {
        return looping;
    }

    @Override
    public int getDelay() {
        return delay;
    }

    @Override
    public float getVolume() {
        return volume;
    }

    @Override
    public float getPitch() {
        return pitch;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public double getZ() {
        return z;
    }

    @Override
    public Attenuation getAttenuation() {
        return attenuation;
    }

    @Override
    public boolean isRelative() {
        return relative;
    }

    @Override
    public String toString() {
        return "SoundInstance[" + location + "]";
    }
}
