package com.kuronami.autohidejei;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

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

    static void tick() {
        while (TOGGLE.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null || minecraft.player == null) {
                continue;
            }
            ToggleFeedback.show(ClientSettings.toggleForcedShow());
        }
    }
}
