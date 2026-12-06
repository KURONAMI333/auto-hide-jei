package com.kuronami.autohidejei;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "autohidejei", dist = Dist.CLIENT)
public class AutoHideJEI {

    public AutoHideJEI(IEventBus modBus, ModContainer container) {
        AutoHideJEIConfig.register(modBus, container);
        modBus.addListener(ToggleKey::register);
        NeoForge.EVENT_BUS.addListener(ToggleKey::onClientTick);
        NeoForge.EVENT_BUS.addListener(ToggleKey::onScreenKeyPressed);
        NeoForge.EVENT_BUS.addListener(ToggleKey::onScreenKeyReleased);
    }
}
