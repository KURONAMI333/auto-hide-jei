package com.kuronami.autohidejei;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;

public final class ToggleKey {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("autohidejei", "main"));

    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.autohidejei.toggle_forced_show",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F6,
            CATEGORY);

    private ToggleKey() {
    }

    static void register() {
        KeyMappingHelper.registerKeyMapping(TOGGLE);
    }

    /**
     * Handles one keyboard event while a screen is open, called from the head of
     * {@code KeyboardHandler.keyPress} before Fabric's screen keyboard events run.
     *
     * <p>Fabric discards its {@code beforeKeyPress}/{@code afterKeyPress} events when an
     * {@code allowKeyPress} listener vetoes the key, and JEI vetoes the keys it handles itself
     * while its search field is focused - the default toggle key included, with a real key
     * event. Vanilla only calls {@link KeyMapping#click} while no screen is open, so the
     * in-game path cannot cover screen presses either. Observing at the head, without
     * cancelling, keeps the key available to JEI and the screen exactly as before.
     * {@link KeyMapping#matches} reads the current binding, so rebinding the key follows along.
     *
     * <p>{@link ScreenKeyGate} keeps the press out of screens that do not show JEI's list, and out
     * of a focused text field - JEI's search field and the creative inventory search field
     * included - when the key is rebound to a printable character.
     *
     * <p>{@code action} is 1 for a press, -1 for a key repeat and 0 for a release, as
     * {@code KeyboardHandler.keyPress} dispatches them to {@code Screen#keyPressed} and
     * {@code Screen#keyReleased}. Repeats reach {@link ToggleControl#onScreenKeyPress}, whose
     * held guard keeps a held key to a single toggle.
     */
    public static void onKeyboardKey(long window, int action, KeyEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getWindow() == null) {
            return;
        }
        // KeyboardHandler drops events that are not for the current window.
        if (window != minecraft.getWindow().handle()) {
            return;
        }
        Screen screen = minecraft.gui.screen();
        if (screen == null) {
            return;
        }
        if (action == 1 || action == -1) {
            if (TOGGLE.matches(event) && ScreenKeyGate.allowsToggle(screen, event.key())) {
                ToggleControl.onScreenKeyPress(event.key());
            }
        } else if (action == 0) {
            if (TOGGLE.matches(event)) {
                ToggleControl.onScreenKeyRelease();
            }
        }
    }

    static void tick() {
        ToggleControl.clearHeldKeyWithoutScreen();
        ToggleControl.clearHeldKeyIfReleased();
        while (TOGGLE.consumeClick()) {
            ToggleControl.toggleInGame();
        }
    }
}
