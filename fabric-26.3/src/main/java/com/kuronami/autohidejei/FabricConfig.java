package com.kuronami.autohidejei;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads config/autohidejei.json on Fabric; the defaults in ClientSettings stand when it is absent. */
final class FabricConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("autohidejei");
    private static final String DEFAULT_JSON = "{\"enabled\":true,\"hideBookmarks\":false}\n";

    private FabricConfig() {
    }

    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("autohidejei.json");
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_JSON);
                return;
            }
            JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            boolean enabled = booleanValue(json, "enabled", true);
            boolean hideBookmarks = booleanValue(json, "hideBookmarks", false);
            ClientSettings.apply(enabled, hideBookmarks);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read autohidejei.json; keeping the defaults. ({})", e.getMessage());
        }
    }

    private static boolean booleanValue(JsonObject json, String key, boolean fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive()
                ? json.get(key).getAsBoolean()
                : fallback;
    }
}
