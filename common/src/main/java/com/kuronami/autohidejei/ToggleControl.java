package com.kuronami.autohidejei;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

/**
 * Applies the "show the list anyway" toggle for both key paths.
 *
 * <p>The in-game path (no screen open) prints the new state to the action bar. The screen path
 * does not: the action bar is covered by the open screen, and the item list drawing or vanishing
 * already answers the press.
 */
public final class ToggleControl {

    /**
     * True while the toggle key is held with a screen open. 26.3 forwards SDL key repeat to
     * {@code Screen#keyPressed} (action {@code InputConstants.REPEAT}) and the screen key events
     * follow that call, so a held key would otherwise flip the list many times a second.
     */
    private static boolean screenKeyHeld;

    /**
     * The physical key code of the held press, as reported with the screen key event - the
     * same value {@link InputConstants#isKeyDown(int)} indexes the keyboard state with.
     * -1 while no press is held.
     */
    private static int screenKeyHeldCode = -1;

    private ToggleControl() {
    }

    /** Toggle from the in-game key path, where the item list is not on screen. */
    public static void toggleInGame() {
        if (!canToggle()) {
            return;
        }
        ToggleFeedback.show(ClientSettings.toggleForcedShow());
    }

    /**
     * Handles one press of the toggle key while a screen is open, without the action bar line.
     * {@code key} is the physical key code reported with the press, remembered so a release
     * that never arrives as an event can still be noticed on a later tick.
     */
    public static void onScreenKeyPress(int key) {
        if (screenKeyHeld) {
            return;
        }
        screenKeyHeld = true;
        screenKeyHeldCode = key;
        if (!canToggle()) {
            return;
        }
        ClientSettings.toggleForcedShow();
    }

    /** Clears the held state so the next press toggles again. */
    public static void onScreenKeyRelease() {
        screenKeyHeld = false;
        screenKeyHeldCode = -1;
    }

    /**
     * Clears the held state while no screen is open. The screen key release event never arrives
     * when the screen closes, or the window loses focus, with the key still held; without this
     * the next press inside a screen would be swallowed.
     */
    public static void clearHeldKeyWithoutScreen() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.gui.screen() == null) {
            screenKeyHeld = false;
            screenKeyHeldCode = -1;
        }
    }

    /**
     * Clears the held state once the key is physically up, even while a screen is open. The
     * release event never arrives when the key is released in the same tick the screen
     * changes under it, and the no-screen clear above cannot fire then either; without this
     * the next press inside a screen would be swallowed as a repeat.
     */
    public static void clearHeldKeyIfReleased() {
        if (!screenKeyHeld || screenKeyHeldCode < 0) {
            return;
        }
        final boolean keyDown;
        try {
            keyDown = InputConstants.isKeyDown(screenKeyHeldCode);
        } catch (RuntimeException ignored) {
            return;
        }
        if (!keyDown) {
            screenKeyHeld = false;
            screenKeyHeldCode = -1;
        }
    }

    private static boolean canToggle() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft != null && minecraft.player != null;
    }
}
