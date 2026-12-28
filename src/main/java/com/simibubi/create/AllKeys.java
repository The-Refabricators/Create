package com.simibubi.create;

import java.util.function.BiConsumer;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.client.ConflictSafeKeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public enum AllKeys {

	TOOL_MENU("toolmenu", GLFW.GLFW_KEY_LEFT_ALT, "Focus Schematic Overlay"),
	ACTIVATE_TOOL(GLFW.GLFW_KEY_LEFT_CONTROL),
	TOOLBELT("toolbelt", GLFW.GLFW_KEY_LEFT_ALT, "Access Nearby Toolboxes"),
	ROTATE_MENU("rotate_menu", GLFW.GLFW_KEY_UNKNOWN, "Open Block Rotation Menu"),

	SHIFT_MODIFIER("shift_modifier", GLFW.GLFW_KEY_LEFT_SHIFT, "Shift Modifier", true),
	CTRL_MODIFIER("ctrl_modifier", GLFW.GLFW_KEY_LEFT_CONTROL, "Ctrl Modifier", true),
	ALT_MODIFIER("alt_modifier", GLFW.GLFW_KEY_LEFT_ALT, "Alt Modifier", true),
	;

	private KeyMapping keybind;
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

	public static void register() {
		for (AllKeys key : values()) {
			if (key.conflictSafe) {
				key.keybind = new ConflictSafeKeyMapping(key.description, key.key, Create.NAME);
			} else {
				key.keybind = new KeyMapping(key.description, key.key, Create.NAME);
			}
			if (!key.modifiable)
				continue;

			KeyBindingHelper.registerKeyBinding(key.keybind);
		}
	}

	// fabric: sometimes after opening the toolbox menu, alt gets stuck as pressed until a screen is opened.
	// why is this needed? why did this only just now break? Good questions! I wish I knew.
	public static void fixBinds() {
		for (AllKeys key : values()) {
			if (key.keybind == null || key.keybind.isUnbound())
				continue;
			InputConstants.Key bound = KeyBindingHelper.getBoundKeyOf(key.keybind);
			if (bound.getType() == InputConstants.Type.MOUSE)
				key.keybind.setDown(isMouseButtonDown(bound.getValue()));
			else
				key.keybind.setDown(isKeyDown(bound.getValue()));
		}
	}

	public KeyMapping getKeybind() {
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

	public int getBoundCode() {
		return KeyBindingHelper.getBoundKeyOf(keybind)
			.getValue();
	}

	public boolean doesModifierAndCodeMatch(int code) {
		return code == getBoundCode();
	}

	public static boolean isKeyDown(int key) {
		if (key < GLFW.GLFW_KEY_SPACE)
			return false;
		return InputConstants.isKeyDown(Minecraft.getInstance()
			.getWindow()
			.getWindow(), key);
	}

	public static boolean isMouseButtonDown(int button) {
		return button >= 0 && GLFW.glfwGetMouseButton(Minecraft.getInstance()
			.getWindow()
			.getWindow(), button) == 1;
	}

	private static boolean isBoundKeyDown(KeyMapping mapping) {
		InputConstants.Key bound = KeyBindingHelper.getBoundKeyOf(mapping);
		if (bound.getType() == InputConstants.Type.MOUSE)
			return isMouseButtonDown(bound.getValue());
		return isKeyDown(bound.getValue());
	}

	public static boolean ctrlDown() {
		return isBoundKeyDown(CTRL_MODIFIER.keybind);
	}

	public static boolean shiftDown() {
		return isBoundKeyDown(SHIFT_MODIFIER.keybind);
	}

	public static boolean altDown() {
		return isBoundKeyDown(ALT_MODIFIER.keybind);
	}

}
