package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ChatMessageEvent;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class MixinChatMessages {

    @ModifyVariable(method = "addMessage", at = @At("HEAD"), argsOnly = true)
    private Component kami$onReceive(Component contents) {
        ChatMessageEvent.Receive event = new ChatMessageEvent.Receive(contents);
        KamiMod.EVENT_BUS.post(event);
        return event.getMessage();
    }

}
