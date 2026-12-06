package com.kuronami.autohidejei.mixin;

import com.kuronami.autohidejei.ClientSettings;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BookmarkOverlay.class)
public abstract class BookmarkOverlayMixin {

    @Inject(method = "isListDisplayed", at = @At("RETURN"), cancellable = true, remap = false)
    private void autohidejei$hideBookmarksWhenNotSearching(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && ClientSettings.shouldHideBookmarks()) {
            cir.setReturnValue(false);
        }
    }
}
