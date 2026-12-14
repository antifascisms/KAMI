package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.BindEvent;
import me.zeroeightsix.kami.event.CharTypedEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class MixinKeyboard {

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    public void onKey(long window, int action, KeyEvent keyEvent, CallbackInfo info) {
        BindEvent event = new BindEvent(keyEvent.key(), keyEvent.keycode(), action);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            info.cancel();
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    public void onOneChar(long window, CharacterEvent characterEvent, CallbackInfo ci) {
        int codepoint = characterEvent.codepoint();
        boolean consumed = false;
        for (char c : Character.toChars(codepoint)) {
            consumed = publishCharEvent(c) || consumed;
        }

        if (consumed)
            ci.cancel();
    }

    private static boolean publishCharEvent(char c) {
        CharTypedEvent event = new CharTypedEvent(c);
        KamiMod.EVENT_BUS.post(event);
        return event.isCancelled();
    }

}
