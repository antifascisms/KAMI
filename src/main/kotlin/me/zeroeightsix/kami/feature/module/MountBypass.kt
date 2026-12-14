package me.zeroeightsix.kami.feature.module

import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.PacketEvent
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse
import net.minecraft.network.protocol.game.ServerboundInteractPacket
@Module.Info(
    name = "MountBypass",
    category = Module.Category.PLAYER,
    description = "Forcefully allows mounting donkeys with chests"
)
object MountBypass : Module() {
    @EventHandler
    private val listener = Listener({ event: PacketEvent.Send ->
        if (mc.player == null || mc.level == null || event.packet !is ServerboundInteractPacket) return@Listener
        if (mc.level?.getEntity(event.packet.entityId) is AbstractChestedHorse) event.cancel()
    })
}
