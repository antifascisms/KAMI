package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.PacketEvent;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
@Mixin(PacketDecoder.class)
public class MixinDecoderHandler {

    @Redirect(method = "decode", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/Packet;read(Lnet/minecraft/network/FriendlyByteBuf;)V"))
    void read(Packet<?> packet, FriendlyByteBuf buf) throws IOException {
        packet.read(buf);
        PacketEvent.Receive receive = new PacketEvent.Receive(packet);
        KamiMod.EVENT_BUS.post(receive);
    }

}
