package com.simibubi.create.foundation.sound;

import com.akashic.modern.client.resources.sounds.AbstractTickableSoundInstance;
import com.akashic.modern.client.resources.sounds.SoundInstance;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;

public class ContinuousSound extends AbstractTickableSoundInstance {

	private float sharedPitch;
	private SoundScape scape;
	private float relativeVolume;

	protected ContinuousSound(SoundEvent event, SoundScape scape, float sharedPitch, float relativeVolume) {
		super(event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
		this.scape = scape;
		this.sharedPitch = sharedPitch;
		this.relativeVolume = relativeVolume;
		this.looping = true;
		this.delay = 0;
		this.relative = false;
	}

	public void remove() {
		stop();
	}

	@Override
	public float getVolume() {
		return scape.getVolume() * relativeVolume;
	}

	@Override
	public float getPitch() {
		return sharedPitch;
	}

	@Override
	public double getX() {
		return scape.getMeanPos().x;
	}

	@Override
	public double getY() {
		return scape.getMeanPos().y;
	}

	@Override
	public double getZ() {
		return scape.getMeanPos().z;
	}

	@Override
	public void tick() {}

}
