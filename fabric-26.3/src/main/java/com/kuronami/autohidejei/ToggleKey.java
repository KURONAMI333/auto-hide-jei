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

    /**
     * Whether the debug modifier (F3 by default) is currently held, tracked from the events
     * observed here. {@link KeyMapping#isDown()} cannot be trusted for this inside a screen:
     * vanilla only maintains it on the fall-through path after the screen declines the key, so
     * a screen-handled press or release can leave it stuck on (or never set it), and the toggle
     * would then be dropped for plain presses after any F3 use - or let through mid-combination.
     */
    private static boolean debugModifierHeld;

    /** Scancode of the held debug modifier press, or -1 while it is not held. */
    private static int debugModifierScancode = -1;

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
     * included - when the key is rebound to a printable character. A press is also dropped while
     * an overlay covers the screen or while the debug modifier (F3 by default) is held, so the
     * press cannot toggle in the middle of a debug key combination; the release still passes,
     * so a held press that began before the modifier went down clears as usual. The modifier
     * state is tracked from the observed events (see {@link #debugModifierHeld}): inside a
     * screen, vanilla does not reliably maintain the modifier's own down flag.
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
        if (minecraft.options != null && minecraft.options.keyDebugModifier.matches(event)) {
            debugModifierHeld = action != 0;
            debugModifierScancode = action != 0 ? event.key() : -1;
        }
        Screen screen = minecraft.gui.screen();
        if (screen == null) {
            return;
        }
        if (action == 1 || action == -1) {
            boolean debugModifierDown = debugModifierHeld
                    && (debugModifierScancode < 0 || InputConstants.isKeyDown(debugModifierScancode));
            if (TOGGLE.matches(event)
                    && ScreenKeyGate.pressContextAllowed(minecraft.gui.overlay() != null, debugModifierDown)
                    && ScreenKeyGate.allowsToggle(screen, event.key())) {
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
