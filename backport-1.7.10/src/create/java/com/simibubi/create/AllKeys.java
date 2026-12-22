package com.simibubi.create;

import java.util.function.BiConsumer;

import com.akashic.modern.blaze3d.platform.GLFW;

import com.akashic.modern.blaze3d.platform.InputConstants;

import net.createmod.catnip.client.ConflictSafeKeyMapping;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;

import cpw.mods.fml.relauncher.Side;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.client.event.RegisterKeyMappingsEvent;
import com.akashic.modern.neoforge.client.settings.KeyModifier;
import com.akashic.modern.client.ModernKeyMapping;

@EventBusSubscriber(Side.CLIENT)
public enum AllKeys {
	TOOL_MENU("toolmenu", GLFW.GLFW_KEY_LEFT_ALT, "Focus Schematic Overlay"),
	ACTIVATE_TOOL(GLFW.GLFW_KEY_LEFT_CONTROL),
	TOOLBELT("toolbelt", GLFW.GLFW_KEY_LEFT_ALT, "Access Nearby Toolboxes"),
	ROTATE_MENU("rotate_menu", GLFW.GLFW_KEY_UNKNOWN, "Open Block Rotation Menu"),

	SHIFT_MODIFIER("shift_modifier", GLFW.GLFW_KEY_LEFT_SHIFT, "Shift Modifier", true),
	CTRL_MODIFIER("ctrl_modifier", GLFW.GLFW_KEY_LEFT_CONTROL, "Ctrl Modifier", true),
	ALT_MODIFIER("alt_modifier", GLFW.GLFW_KEY_LEFT_ALT, "Alt Modifier", true),
	;

	private KeyBinding keybind;
	private final String description;
	private final String translation;
	private final int key;
	private final boolean modifiable;
	private final boolean conflictSafe;

	AllKeys(int defaultKey) {
		this("", defaultKey, "");
	}

	AllKeys(String description, int defaultKey, String translation) {
		this(description, defaultKey, translation, false);
	}

	AllKeys(String description, int defaultKey, String translation, boolean conflictSafe) {
		this.description = Create.ID + ".keyinfo." + description;
		this.key = defaultKey;
		this.modifiable = !description.isEmpty();
		this.translation = translation;
		this.conflictSafe = conflictSafe;
	}

	public static void provideLang(BiConsumer<String, String> consumer) {
		for (AllKeys key : values())
			if (key.modifiable)
				consumer.accept(key.description, key.translation);
	}

	@SubscribeEvent
	public static void register(RegisterKeyMappingsEvent event) {
		for (AllKeys key : values()) {
			if (key.conflictSafe) {
				key.keybind = new ConflictSafeKeyMapping(key.description, key.key, Create.NAME);
			} else {
				key.keybind = new ModernKeyMapping(key.description, key.key, Create.NAME);
			}
			if (!key.modifiable)
				continue;

			event.register(key.keybind);
		}
	}

	public KeyBinding getKeybind() {
		return keybind;
	}

	public boolean isPressed() {
		if (!modifiable)
			return isKeyDown(key);
		return keybind.isDown();
	}

	public String getBoundKey() {
		return keybind.getTranslatedKeyMessage()
			.getString()
			.toUpperCase();
	}

	public boolean doesModifierAndCodeMatch(int code) {
		boolean codeMatches = code == keybind.getKey().getValue();

		boolean modifierMatches;
		KeyModifier modifier = keybind.getKeyModifier();
		if (modifier == KeyModifier.NONE) {
			modifierMatches = true;
		} else {
			modifierMatches = KeyModifier.getActiveModifiers().contains(modifier);
		}

		return codeMatches && modifierMatches;
	}

	public static boolean isKeyDown(int key) {
		if (key == InputConstants.UNKNOWN.getValue())
			return false;

		return InputConstants.isKeyDown(Minecraft.getMinecraft()
			.getWindow()
			.getWindow(), key);
	}

	public static boolean isMouseButtonDown(int button) {
		return GLFW.glfwGetMouseButton(Minecraft.getMinecraft()
			.getWindow()
			.getWindow(), button) == 1;
	}

	public static boolean ctrlDown() {
		return CTRL_MODIFIER.keybind.isDown();
	}

	public static boolean shiftDown() {
		return SHIFT_MODIFIER.keybind.isDown();
	}

	public static boolean altDown() {
		return ALT_MODIFIER.keybind.isDown();
	}
}
