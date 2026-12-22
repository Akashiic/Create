package com.akashic.modern.client.resources.sounds;

import net.minecraft.entity.Entity;

import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;

/** Som que acompanha uma entidade. */
public class EntityBoundSoundInstance extends AbstractTickableSoundInstance {

    private final Entity entity;

    public EntityBoundSoundInstance(SoundEvent event, SoundSource source, float volume, float pitch, Entity entity) {
        super(event, source, SoundInstance.createUnseededRandom());
        this.volume = volume;
        this.pitch = pitch;
        this.entity = entity;
        follow();
    }

    private void follow() {
        x = entity.getX();
        y = entity.getY();
        z = entity.getZ();
    }

    @Override
    public boolean canPlaySound() {
        return !entity.isSilent();
    }

    @Override
    public void tick() {
        if (entity.isRemoved()) stop();
        else follow();
    }
}
