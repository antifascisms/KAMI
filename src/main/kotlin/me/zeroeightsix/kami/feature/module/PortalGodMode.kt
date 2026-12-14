package me.zeroeightsix.kami.feature.module

import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.PacketEvent.Send
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket
@Module.Info(name = "PortalGodMode", category = Module.Category.PLAYER)
object PortalGodMode : Module() {
    var sent: ServerboundAcceptTeleportationPacket? = null

    override fun onEnable() {
        sent = null
    }

    override fun onDisable() {
        sent?.let {
            mc.connection?.sendPacket(sent)
        }
    }

    @EventHandler
    var listener = Listener({ event: Send ->
        if (event.packet is ServerboundAcceptTeleportationPacket) {
            event.cancel()
            sent = event.packet
        }
    })
}
