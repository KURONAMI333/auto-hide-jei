package com.kuronami.autohidejei;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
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
     * included - when the key is rebound to a printable character.
     */
    static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (TOGGLE.matches(event.getKeyEvent())
                && ScreenKeyGate.allowsToggle(event.getScreen(), event.getKey())) {
            ToggleControl.onScreenKeyPress(event.getKey());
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
