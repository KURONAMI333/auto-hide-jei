package com.kuronami.autohidejei.mixin;

import com.kuronami.autohidejei.ClientSettings;
import mezz.jei.gui.filter.IFilterTextSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The controller class is package-private in JEI, so the target is named as a string.
@Mixin(targets = "mezz.jei.gui.overlay.IngredientListOverlayController")
public abstract class IngredientListOverlayControllerMixin {

    @Shadow
    @Final
    private IFilterTextSource filterTextSource;

    @Inject(method = "isListHiddenWhenNotSearching", at = @At("RETURN"), cancellable = true, remap = false)
    private void autohidejei$hideWhenNotSearching(CallbackInfoReturnable<Boolean> cir) {
        String filterText = this.filterTextSource.getFilterText();
        ClientSettings.markFilterText(filterText);
        if (!cir.getReturnValue() && ClientSettings.shouldHideIngredientList(filterText)) {
            cir.setReturnValue(true);
        }
    }
}
