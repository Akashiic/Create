package net.createmod.catnip.gui;

import com.akashic.modern.blaze3d.platform.Lighting;

public interface ILightingSettings {

	void applyLighting();

	ILightingSettings DEFAULT_3D = Lighting::setupFor3DItems;
	ILightingSettings DEFAULT_FLAT = Lighting::setupForFlatItems;

}
