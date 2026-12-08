package com.kuronami.autohidejei;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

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

    static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
    }

    static void onClientTick(ClientTickEvent.Post event) {
        tick();
    }

    /**
     * Vanilla only calls {@link KeyMapping#click} while no screen is open, so a press in an open
     * inventory never reaches {@link KeyMapping#consumeClick()}. The {@code Pre} phase runs before
     * {@code Screen#keyPressed}, so a focused search field cannot swallow the key either.
     * {@link KeyMapping#matches} reads the current binding, so rebinding the key follows along.
     *
     * <p>{@link ScreenKeyGate} keeps the press out of screens that do not show JEI's list, and out
     * of a focused text field - JEI's search field and the creative inventory search field
     * included - when the key is rebound to a printable character. A press is also dropped while
     * an overlay covers the screen or while the debug modifier (F3 by default) is held, so the
     * press cannot toggle in the middle of a debug key combination; the release still passes.
     *
     * <p>NeoForge posts {@code Pre} only while a screen is open, so the modifier state cannot be
     * latched from these events alone: a modifier pressed before the screen opened would be
     * missed, and one released while no {@code Pre} is delivered would stay latched. The physical
     * keyboard state behind vanilla's own {@code isKeyDown} checks needs no event history, follows
     * a rebind through the modifier mapping's current key, and clears itself on release.
     */
    static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (TOGGLE.matches(event.getKeyEvent())
                && ScreenKeyGate.pressContextAllowed(overlayPresent(), debugModifierDown())
                && ScreenKeyGate.allowsToggle(event.getScreen(), event.getKey())) {
            ToggleControl.onScreenKeyPress(event.getKey());
        }
    }

    private static boolean overlayPresent() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft != null && minecraft.gui != null && minecraft.gui.overlay() != null;
    }

    private static boolean debugModifierDown() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null || minecraft.options.keyDebugModifier == null) {
            return false;
        }
        InputConstants.Key key = minecraft.options.keyDebugModifier.getKey();
        if (key == null || key.getType() != InputConstants.Type.KEYBOARD || key.getValue() < 0) {
            return false;
        }
        try {
            return InputConstants.isKeyDown(key.getValue());
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    static void onScreenKeyReleased(ScreenEvent.KeyReleased.Pre event) {
        if (TOGGLE.matches(event.getKeyEvent())) {
            ToggleControl.onScreenKeyRelease();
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
