package com.kuronami.autohidejei.mixin;

import com.kuronami.autohidejei.ToggleKey;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Observes every key press at the head of {@link KeyboardHandler#keyPress}, before Fabric's
 * screen keyboard events run. Fabric skips its {@code beforeKeyPress}/{@code afterKeyPress}
 * entirely when an {@code allowKeyPress} listener vetoes the key, and JEI vetoes keys it
 * handles itself while its search field is focused - including the default toggle key with a
 * real key event. Observing here, without cancelling, keeps the key available to JEI and the
 * screen exactly as before.
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {

    @Inject(method = "keyPress", at = @At("HEAD"))
    private void autohidejei$onKeyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
        ToggleKey.onKeyboardKey(window, action, event);
    }
}
