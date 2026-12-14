package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ScreenEvent;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public abstract class MixinGui {

    @Shadow
    public abstract Screen screen();

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen openScreen(Screen screen) {
        Screen current = screen();
        ScreenEvent.Closed closedEvent = new ScreenEvent.Closed(current);
        KamiMod.EVENT_BUS.post(closedEvent);
        if (closedEvent.isCancelled()) {
            return current;
        }
        ScreenEvent.Displayed displayedEvent = new ScreenEvent.Displayed(screen);
        KamiMod.EVENT_BUS.post(displayedEvent);
        if (displayedEvent.isCancelled()) {
            return current;
        }
        return displayedEvent.getScreen();
    }

}
