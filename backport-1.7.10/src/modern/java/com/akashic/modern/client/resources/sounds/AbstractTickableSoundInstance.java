package com.akashic.modern.client.resources.sounds;

import java.util.Random;

import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;

public abstract class AbstractTickableSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {

    private boolean stopped;

    protected AbstractTickableSoundInstance(SoundEvent event, SoundSource source, Random random) {
        super(event, source, random);
    }

    @Override
    public boolean isStopped() {
        return stopped;
    }

    /** Não volta mais a tocar, nem se estava para repetir. */
    protected final void stop() {
        stopped = true;
        looping = false;
    }
}
