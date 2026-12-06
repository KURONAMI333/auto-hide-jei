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

    /** GLFW keyboard codes 32 to 96 are the printable ASCII keys (space to grave accent). */
    private static boolean isPrintableKey(int key) {
        return key >= 32 && key <= 96;
    }
}
