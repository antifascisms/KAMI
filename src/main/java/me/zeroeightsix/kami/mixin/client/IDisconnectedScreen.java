package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(DisconnectedScreen.class)
public interface IDisconnectedScreen {

    @Accessor
    Screen getParent();
    @Accessor
    Component getReason();

}
