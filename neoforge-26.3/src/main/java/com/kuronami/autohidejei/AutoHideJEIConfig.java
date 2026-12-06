package com.kuronami.autohidejei;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class AutoHideJEIConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .translation("autohidejei.configuration.enabled")
            .define("enabled", true);

    private static final ModConfigSpec.BooleanValue HIDE_BOOKMARKS = BUILDER
            .translation("autohidejei.configuration.hide_bookmarks")
            .define("hideBookmarks", false);

    static final ModConfigSpec SPEC = BUILDER.build();

    private AutoHideJEIConfig() {
    }

    static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC, "autohidejei-client.toml");
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(AutoHideJEIConfig::onConfigChanged);
    }

    /**
     * The CLIENT spec is the only config this mod owns, so a reload of another mod's config (or
     * our own on world unload, when the config is going away) must not republish values.
     */
    private static void onConfigChanged(ModConfigEvent event) {
        if (event instanceof ModConfigEvent.Unloading) {
            return;
        }
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }
        sync();
    }

    static void sync() {
        ClientSettings.apply(ENABLED.get(), HIDE_BOOKMARKS.get());
    }
}
