package com.kuronami.autohidejei;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AutoHideJEI implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricConfig.load();
        ToggleKey.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> ToggleKey.tick());
    }
}
