package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ChatMessageEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinSendChat {

    private String kami$pendingChat;

    /**
     * Chat messages are signed, so they have to be modified before the signature is created (unlike in 1.16, where the
     * packet itself could be modified).
     */
    @ModifyVariable(method = "sendChat", at = @At("HEAD"), argsOnly = true)
    private String kami$onSendChat(String content) {
        ChatMessageEvent.Send event = new ChatMessageEvent.Send(content, false);
        KamiMod.EVENT_BUS.post(event);
        kami$pendingChat = event.isCancelled() ? null : event.getMessage();
        return event.getMessage();
    }

    @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
    private void kami$cancelChat(String content, CallbackInfo ci) {
        if (kami$pendingChat == null) ci.cancel();
    }

    @ModifyVariable(method = "sendCommand", at = @At("HEAD"), argsOnly = true)
    private String kami$onSendCommand(String command) {
        ChatMessageEvent.Send event = new ChatMessageEvent.Send(command, true);
        KamiMod.EVENT_BUS.post(event);
        return event.getMessage();
    }

}
