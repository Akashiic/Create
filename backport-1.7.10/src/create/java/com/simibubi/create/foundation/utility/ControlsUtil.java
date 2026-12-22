package com.simibubi.create.foundation.utility;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.simibubi.create.AllKeys;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

public class ControlsUtil {

	private static List<KeyBinding> standardControls;

	public static List<KeyBinding> getControls() {
		if (standardControls == null) {
			GameSettings gameSettings = Minecraft.getMinecraft().gameSettings;
			standardControls = new ArrayList<>(6);
			standardControls.add(gameSettings.keyUp);
			standardControls.add(gameSettings.keyDown);
			standardControls.add(gameSettings.keyLeft);
			standardControls.add(gameSettings.keyRight);
			standardControls.add(gameSettings.keyJump);
			standardControls.add(gameSettings.keyShift);
		}
		return standardControls;
	}

	public static boolean isActuallyPressed(KeyBinding kb) {
		InputConstants.Key key = kb.getKey();
		if (key.getType() == InputConstants.Type.MOUSE) {
			return AllKeys.isMouseButtonDown(key.getValue());
		} else {
			return AllKeys.isKeyDown(key.getValue());
		}
	}

}
