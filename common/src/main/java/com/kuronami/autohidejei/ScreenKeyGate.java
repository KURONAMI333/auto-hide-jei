package com.kuronami.autohidejei;

import mezz.jei.gui.recipes.RecipesGui;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/**
 * Decides whether a press of the toggle key in an open screen belongs to this mod.
 *
 * <p>The key binding is free-form, so without a limit it also toggled from chat, the pause
 * menu and other mods' screens, where JEI's item list is not what the press is about. It is
 * kept to the screens that show the list: container screens and JEI's recipe screen.
 *
 * <p>When the key is rebound to a printable character, typing that character into a focused
 * text field must not toggle: the field is what the player is using. Function keys such as the
 * default F6 are never typed, so the default binding still toggles from JEI's search field.
 */
public final class ScreenKeyGate {

    private ScreenKeyGate() {
    }

    public static boolean allowsToggle(Screen screen, int key) {
        if (screen == null) {
            return false;
        }
        if (!(screen instanceof AbstractContainerScreen<?>) && !(screen instanceof RecipesGui)) {
            return false;
        }
        return !(isPrintableKey(key) && screen.getFocused() instanceof EditBox);
    }

    /**
     * Whether {@code key} types a character. Minecraft 26.3 reports keys as USB HID usage codes
     * (the values SDL calls scancodes), not GLFW codes: letters and digits are 4 to 39, space and
     * the punctuation keys 44 to 56, the keypad 84 to 99 and 103, the extra backslash key of ISO
     * keyboards 100, and the Japanese and other international keys 135 to 139. F1 to F12 (58 to
     * 69) and F13 to F24 (104 to 115) are not in any of these ranges.
     */
    static boolean isPrintableKey(int key) {
        return (key >= 4 && key <= 39)
                || (key >= 44 && key <= 56)
                || (key >= 84 && key <= 100)
                || key == 103
                || (key >= 135 && key <= 139);
    }
}
