package com.kuronami.autohidejei;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

public final class ToggleKey {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("autohidejei", "main"));

    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.autohidejei.toggle_forced_show",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F6,
            CATEGORY);

    /** Screens that already carry the key listeners. {@code AFTER_INIT} also runs on window resize. */
    private static final Set<Screen> HOOKED_SCREENS =
            Collections.newSetFromMap(new WeakHashMap<Screen, Boolean>());

    private ToggleKey() {
    }

    static void register() {
        KeyMappingHelper.registerKeyMapping(TOGGLE);
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!HOOKED_SCREENS.add(screen)) {
                return;
            }
            ScreenKeyboardEvents.afterKeyPress(screen).register((handledScreen, event) -> {
                if (TOGGLE.matches(event) && ScreenKeyGate.allowsToggle(handledScreen, event.key())) {
                    ToggleControl.onScreenKeyPress(event.key());
                }
            });
            ScreenKeyboardEvents.afterKeyRelease(screen).register((handledScreen, event) -> {
                if (TOGGLE.matches(event)) {
                    ToggleControl.onScreenKeyRelease();
                }
            });
        });
    }

    static void tick() {
        ToggleControl.clearHeldKeyWithoutScreen();
        ToggleControl.clearHeldKeyIfReleased();
        while (TOGGLE.consumeClick()) {
            ToggleControl.toggleInGame();
        }
    }
}
