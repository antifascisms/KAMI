package me.zeroeightsix.kami.feature.module.player;

import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.PositionMoveRotation;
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
            ClientboundPlayerPositionPacket packet = (ClientboundPlayerPositionPacket) event.getPacket();
            PositionMoveRotation change = packet.change();
            // Keep our own rotation: zero for relative axes, our current angle for absolute ones
            float yRot = packet.relatives().contains(Relative.Y_ROT) ? 0f : mc.player.getYRot();
            float xRot = packet.relatives().contains(Relative.X_ROT) ? 0f : mc.player.getXRot();
            ((IPlayerPositionLookS2CPacket) (Object) packet).setChange(new PositionMoveRotation(change.position(), change.deltaMovement(), yRot, xRot));
        }
    });

}
