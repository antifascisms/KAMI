package me.zeroeightsix.kami.mixin.client;

import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ClientboundSystemChatPacket.class)
public interface IChatMessageS2CPacket {

    @Accessor
    void setMessage(Component text);
    @Accessor
    Component getMessage();

}
