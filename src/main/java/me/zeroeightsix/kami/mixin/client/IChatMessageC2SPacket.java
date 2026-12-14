package me.zeroeightsix.kami.mixin.client;

import net.minecraft.network.protocol.game.ServerboundChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ServerboundChatPacket.class)
public interface IChatMessageC2SPacket {

    @Accessor
    String getChatMessage();

    @Accessor
    void setChatMessage(String newMessage);

}
