package com.simibubi.create.content.redstone.thresholdSwitch;

import com.akashic.modern.network.chat.MutableComponent;

public interface ThresholdSwitchObservable {
	
	public int getMaxValue();
	
	public int getMinValue();
	
	public int getCurrentValue();

	public MutableComponent format(int value);
	
}
