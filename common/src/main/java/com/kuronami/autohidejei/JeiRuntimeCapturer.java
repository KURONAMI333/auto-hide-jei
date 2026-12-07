package com.kuronami.autohidejei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

/**
 * Captures JEI's runtime so {@link ScreenKeyGate} can ask JEI whether its search field has
 * keyboard focus. JEI handles that field itself, below the screen's widget tree, so the
 * screen's focused widget never shows it.
 *
 * <p>Loaded only by JEI: on NeoForge JEI finds this class by the {@link JeiPlugin}
 * annotation scan, on Fabric by the {@code jei_mod_plugin} entrypoint. Until JEI hands
 * over its runtime the gate answers "no focus".
 */
@JeiPlugin
public final class JeiRuntimeCapturer implements IModPlugin {

    private static final Identifier PLUGIN_UID = Identifier.fromNamespaceAndPath("autohidejei", "plugin");

    private static volatile IJeiRuntime runtime;

    static IJeiRuntime runtime() {
        return runtime;
    }

    static void setRuntime(IJeiRuntime captured) {
        runtime = captured;
    }

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        setRuntime(jeiRuntime);
    }

    @Override
    public void onRuntimeUnavailable() {
        setRuntime(null);
    }
}
