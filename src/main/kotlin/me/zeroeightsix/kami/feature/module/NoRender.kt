package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.PacketEvent
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.protocol.game.ClientboundAddExperienceOrbPacket
import net.minecraft.network.protocol.game.ClientboundExplodePacket
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket
import net.minecraft.network.protocol.game.ClientboundAddMobPacket
@Module.Info(
    name = "NoRender",
    category = Module.Category.RENDER,
    description = "Prevent rendering of certain things"
)
object NoRender : Module() {
    @Setting
    private var mobs = false

    @Setting
    private var objects = false

    @Setting
    private var experienceOrbs = true

    @Setting
    var fire = true

    @Setting
    private var explosions = true

    @Setting
    var beaconBeams = false

    @Setting
    private var skyLightUpdates = true

    @EventHandler
    private val receiveListener = Listener({ event: PacketEvent.Receive ->
        val packet = event.packet
        when {
            packet is ClientboundAddMobPacket && mobs -> event.cancel()
            packet is ClientboundAddEntityPacket && objects -> event.cancel()
            packet is ClientboundAddExperienceOrbPacket && experienceOrbs -> event.cancel()
            packet is ClientboundExplodePacket && explosions -> event.cancel()
            packet is ClientboundLightUpdatePacket && skyLightUpdates -> event.cancel()
        }
    })
}
