package com.kuronami.autohidejei;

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

    private ToggleControl() {
    }

    /** Toggle from the in-game key path, where the item list is not on screen. */
    public static void toggleInGame() {
        if (!canToggle()) {
            return;
        }
        ToggleFeedback.show(ClientSettings.toggleForcedShow());
    }

    /** Handles one press of the toggle key while a screen is open, without the action bar line. */
    public static void onScreenKeyPress() {
        if (screenKeyHeld) {
            return;
        }
        screenKeyHeld = true;
        if (!canToggle()) {
            return;
        }
        ClientSettings.toggleForcedShow();
    }

    /** Clears the held state so the next press toggles again. */
    public static void onScreenKeyRelease() {
        screenKeyHeld = false;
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
        }
    }

    private static boolean canToggle() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft != null && minecraft.player != null;
    }
}
