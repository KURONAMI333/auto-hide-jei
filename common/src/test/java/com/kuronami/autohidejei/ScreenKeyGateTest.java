package com.kuronami.autohidejei;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.List;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

/**
 * Guards the key ranges in {@link ScreenKeyGate#isPrintableKey(int)} against the values Minecraft
 * 26.3 actually reports, and the text-field focus detection behind
 * {@link ScreenKeyGate#allowsToggle(boolean, int, boolean)}.
 *
 * <p>26.3 hands keys to screens as USB HID usage codes (SDL calls them scancodes), so the default
 * F6 toggle arrives as 63. An earlier version tested GLFW-style 32..96 and treated F6 as a typed
 * character, which silently dropped the toggle while JEI's search field had focus. The values here
 * are the ones from the in-game runs: F6 = 63, A = 4, Enter = 40, Escape = 41, Tab = 43.
 *
 * <p>The focus cases below imitate the two fields the screen's focused widget cannot see: JEI's
 * search field, asked through {@link IIngredientListOverlay#hasKeyboardFocus()} on a fake runtime,
 * and the creative inventory search field, an {@code EditBox} child carrying only its own focused
 * flag. A printable key (A = 4) typed into either must not toggle; F6 (63) still must.
 */
class ScreenKeyGateTest {

    @Test
    void functionKeysAreNotTyped() {
        // F1..F12 are 58..69.
        for (int key = 58; key <= 69; key++) {
            assertFalse(ScreenKeyGate.isPrintableKey(key), "F" + (key - 57) + " (" + key + ")");
        }
        // The default toggle key, named so a range edit cannot quietly drop it.
        assertFalse(ScreenKeyGate.isPrintableKey(63), "F6 (63)");
    }

    @Test
    void lettersAndDigitsAreTyped() {
        assertTrue(ScreenKeyGate.isPrintableKey(4), "A (4)");
        assertTrue(ScreenKeyGate.isPrintableKey(29), "Z (29)");
        assertTrue(ScreenKeyGate.isPrintableKey(30), "1 (30)");
        assertTrue(ScreenKeyGate.isPrintableKey(39), "0 (39)");
        // A..Z and 1..0 are adjacent ranges: 4..29 and 30..39.
        for (int key = 4; key <= 39; key++) {
            assertTrue(ScreenKeyGate.isPrintableKey(key), "letter or digit (" + key + ")");
        }
    }

    @Test
    void punctuationAndSpaceAreTyped() {
        assertTrue(ScreenKeyGate.isPrintableKey(44), "space (44)");
        assertTrue(ScreenKeyGate.isPrintableKey(56), "slash (56)");
    }

    @Test
    void editingAndModifierKeysAreNotTyped() {
        assertFalse(ScreenKeyGate.isPrintableKey(40), "Enter (40)");
        assertFalse(ScreenKeyGate.isPrintableKey(41), "Escape (41)");
        assertFalse(ScreenKeyGate.isPrintableKey(43), "Tab (43)");
        // The keys between the letter block and the punctuation block.
        assertFalse(ScreenKeyGate.isPrintableKey(42), "Backspace (42)");
        assertFalse(ScreenKeyGate.isPrintableKey(57), "Caps Lock (57)");
    }

    @Test
    void printableKeyInJeiSearchFieldDoesNotToggleButF6Does() {
        IJeiRuntime runtime = fakeJeiRuntime(true);
        assertTrue(ScreenKeyGate.jeiSearchFocused(runtime), "the fake JEI search field has focus");

        boolean textFieldFocused = ScreenKeyGate.textFieldFocused(null, List.of(), runtime);
        assertFalse(ScreenKeyGate.allowsToggle(true, 4, textFieldFocused), "A (4) typed into JEI search");
        assertTrue(ScreenKeyGate.allowsToggle(true, 63, textFieldFocused), "F6 (63) in JEI search");
    }

    @Test
    void printableKeyInCreativeSearchFieldDoesNotToggleButF6Does() {
        // The creative search box sets only its own widget flag; the screen's focused widget
        // stays unset, so the focused argument is null and only the children scan can see it.
        boolean textFieldFocused =
                ScreenKeyGate.textFieldFocused(null, List.of(new FakeEditBox(true)), null);
        assertFalse(ScreenKeyGate.allowsToggle(true, 4, textFieldFocused), "A (4) typed into creative search");
        assertTrue(ScreenKeyGate.allowsToggle(true, 63, textFieldFocused), "F6 (63) in creative search");

        boolean unfocused = ScreenKeyGate.textFieldFocused(null, List.of(new FakeEditBox(false)), null);
        assertFalse(unfocused, "an unfocused search box is not a text field in use");
        assertTrue(ScreenKeyGate.allowsToggle(true, 4, unfocused), "A (4) with no field focused");
    }

    @Test
    void theScreensFocusedWidgetStillCountsAsATextField() {
        boolean textFieldFocused =
                ScreenKeyGate.textFieldFocused(new FakeEditBox(false), List.of(), null);
        assertTrue(textFieldFocused, "screen.getFocused() is the field, whatever its own flag says");
        assertFalse(ScreenKeyGate.allowsToggle(true, 4, textFieldFocused));
        assertTrue(ScreenKeyGate.allowsToggle(true, 63, textFieldFocused));
    }

    @Test
    void overlayOrDebugModifierBlocksThePressContext() {
        assertTrue(ScreenKeyGate.pressContextAllowed(false, false), "plain press in a screen");
        assertFalse(ScreenKeyGate.pressContextAllowed(true, false), "overlay covering the screen");
        assertFalse(ScreenKeyGate.pressContextAllowed(false, true), "debug modifier (F3) held");
        assertFalse(ScreenKeyGate.pressContextAllowed(true, true), "both");
    }

    @Test
    void withoutAJeiRuntimeItsSearchFieldCountsAsUnfocused() {
        assertFalse(ScreenKeyGate.jeiSearchFocused(null));
        assertFalse(ScreenKeyGate.jeiSearchFocused(fakeJeiRuntime(false)));
        assertTrue(ScreenKeyGate.allowsToggle(true, 4, false), "A (4) toggles when nothing holds focus");
        assertFalse(ScreenKeyGate.allowsToggle(false, 63, false), "a screen without the list never toggles");
    }

    /** A fake JEI runtime whose ingredient list overlay reports the given keyboard focus. */
    private static IJeiRuntime fakeJeiRuntime(boolean searchFieldFocused) {
        IIngredientListOverlay overlay = (IIngredientListOverlay) Proxy.newProxyInstance(
                ScreenKeyGateTest.class.getClassLoader(),
                new Class<?>[] {IIngredientListOverlay.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("hasKeyboardFocus")) {
                        return searchFieldFocused;
                    }
                    return defaultValue(method.getReturnType());
                });
        return (IJeiRuntime) Proxy.newProxyInstance(
                ScreenKeyGateTest.class.getClassLoader(),
                new Class<?>[] {IJeiRuntime.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getIngredientListOverlay")) {
                        return overlay;
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return false;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        return null;
    }

    /**
     * An {@code EditBox} carrying only its own focused flag, the way the creative inventory
     * search box holds it. The vanilla {@code setFocused} would reach for the running game
     * instance, so the flag is kept here instead.
     */
    private static final class FakeEditBox extends EditBox {

        private boolean focused;

        FakeEditBox(boolean focused) {
            super(null, 0, 0, 100, 20, Component.literal("search"));
            this.focused = focused;
        }

        @Override
        public void setFocused(boolean focused) {
            this.focused = focused;
        }

        @Override
        public boolean isFocused() {
            return this.focused;
        }
    }
}
