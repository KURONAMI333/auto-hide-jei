package com.kuronami.autohidejei;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Guards the key ranges in {@link ScreenKeyGate#isPrintableKey(int)} against the values Minecraft
 * 26.3 actually reports.
 *
 * <p>26.3 hands keys to screens as USB HID usage codes (SDL calls them scancodes), so the default
 * F6 toggle arrives as 63. An earlier version tested GLFW-style 32..96 and treated F6 as a typed
 * character, which silently dropped the toggle while JEI's search field had focus. The values here
 * are the ones from the in-game runs: F6 = 63, A = 4, Enter = 40, Escape = 41, Tab = 43.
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
}
