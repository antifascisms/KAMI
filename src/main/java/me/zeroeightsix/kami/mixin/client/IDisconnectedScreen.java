package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.DisconnectionDetails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DisconnectedScreen.class)
public interface IDisconnectedScreen {
    @Accessor("parent")
    Screen getParent();

    @Accessor("details")
    DisconnectionDetails getDetails();
}
