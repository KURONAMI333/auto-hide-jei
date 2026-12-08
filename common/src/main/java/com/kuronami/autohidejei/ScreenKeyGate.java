package com.kuronami.autohidejei;

import java.util.List;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.gui.recipes.RecipesGui;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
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
 * text field must not toggle: the field is what the player is using. The screen's focused
 * widget alone does not cover the two search fields players actually type in. JEI's search
 * field is not a screen child at all - JEI handles its input itself - so its focus comes
 * from {@link IIngredientListOverlay#hasKeyboardFocus()} through the captured JEI runtime,
 * and with no runtime captured it counts as unfocused. The creative inventory search field
 * is a screen child, but selecting the search tab only sets the widget's own focused flag
 * ({@code EditBox.setFocused}) without updating the screen's focused widget, so the
 * children are scanned for a focused {@code EditBox} as well. Function keys such as the
 * default F6 are never typed, so the default binding still toggles from either field.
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
        return allowsToggle(
                true, key, textFieldFocused(screen.getFocused(), screen.children(), JeiRuntimeCapturer.runtime()));
    }

    /** The gate with its inputs already resolved, so tests can feed fake focus states in. */
    static boolean allowsToggle(boolean eligibleScreen, int key, boolean textFieldFocused) {
        return eligibleScreen && !(isPrintableKey(key) && textFieldFocused);
    }

    /**
     * Whether the game's input context lets a screen key press through at all. An overlay on
     * top of the screen (for example the resource reload overlay) owns the keyboard, and the
     * debug modifier (F3 by default) turns the press into a debug key combination, so a press
     * arriving in either state is not the player's toggle press.
     */
    static boolean pressContextAllowed(boolean overlayPresent, boolean debugModifierDown) {
        return !overlayPresent && !debugModifierDown;
    }

    static boolean textFieldFocused(
            GuiEventListener focused, List<? extends GuiEventListener> children, IJeiRuntime jeiRuntime) {
        return focused instanceof EditBox || childTextFieldFocused(children) || jeiSearchFocused(jeiRuntime);
    }

    /**
     * Whether any child text field carries focus itself. The creative inventory search field
     * is focused this way: the widget flag is set while the screen's focused widget stays
     * unset, so {@code screen.getFocused()} never shows it.
     */
    static boolean childTextFieldFocused(List<? extends GuiEventListener> children) {
        if (children == null) {
            return false;
        }
        for (GuiEventListener child : children) {
            if (child instanceof EditBox editBox && editBox.isFocused()) {
                return true;
            }
        }
        return false;
    }

    /** Whether JEI's search field has keyboard focus, or false when JEI's runtime is unavailable. */
    static boolean jeiSearchFocused(IJeiRuntime runtime) {
        if (runtime == null) {
            return false;
        }
        try {
            IIngredientListOverlay overlay = runtime.getIngredientListOverlay();
            return overlay != null && overlay.hasKeyboardFocus();
        } catch (RuntimeException ignored) {
            // A runtime that cannot hand over its overlay must not break key handling.
            return false;
        }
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
