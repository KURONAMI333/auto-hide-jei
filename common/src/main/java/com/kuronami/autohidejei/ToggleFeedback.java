package com.kuronami.autohidejei;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Shows the toggle state as a short overlay line. */
public final class ToggleFeedback {

    private ToggleFeedback() {
    }

    public static void show(boolean forcedShow) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.player == null) {
            return;
        }
        minecraft.player.sendOverlayMessage(
                Component.translatable(forcedShow ? "message.autohidejei.list_shown" : "message.autohidejei.list_hidden"));
    }
}
