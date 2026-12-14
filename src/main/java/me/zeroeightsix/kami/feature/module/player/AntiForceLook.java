package me.zeroeightsix.kami.feature.module.player;

import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.PacketEvent;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.mixin.client.IPlayerPositionLookS2CPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
@Module.Info(name = "AntiForceLook", category = Module.Category.PLAYER)
public class AntiForceLook extends Module {

    @EventHandler
    Listener<PacketEvent.Receive> receiveListener = new Listener<>(event -> {
        if (mc.player == null) return;
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
            IPlayerPositionLookS2CPacket yawPitch = (IPlayerPositionLookS2CPacket) event.getPacket();
            yawPitch.setYBodyRot(mc.player.yaw);
            yawPitch.setPitch(mc.player.pitch);
        }
    });

}
