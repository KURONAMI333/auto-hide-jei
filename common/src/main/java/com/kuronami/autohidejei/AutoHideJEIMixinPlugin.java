package com.kuronami.autohidejei;

import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Release builds use defaultRequire 0, so an injector that no longer matches JEI is skipped
 * silently. This plugin only reports that case in the log; JEI then shows its lists exactly
 * as its own settings say, and the bookmark search tracker stays unconfirmed, which keeps
 * bookmarks visible as well.
 */
public final class AutoHideJEIMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger("autohidejei");

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.endsWith(".IngredientListOverlayControllerMixin")) {
            if (!HookCheck.listHookPresent(targetClass)) {
                LOGGER.warn("JEI's IngredientListOverlayController changed; the item list is left to JEI.");
            }
        } else if (mixinClassName.endsWith(".BookmarkOverlayMixin")) {
            if (!HookCheck.bookmarkHookPresent(targetClass)) {
                LOGGER.warn("JEI's BookmarkOverlay changed; bookmarks are left as JEI shows them.");
            }
        }
    }
}
