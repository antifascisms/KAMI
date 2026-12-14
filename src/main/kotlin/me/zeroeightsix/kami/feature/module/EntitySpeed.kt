package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.EventHook
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.CanBeControlledEvent
import me.zeroeightsix.kami.event.RenderGuiEvent
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.mixin.client.IEntity
import me.zeroeightsix.kami.util.EntityUtil
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.animal.equine.AbstractHorse
import net.minecraft.world.entity.animal.equine.Horse
import net.minecraft.world.entity.animal.pig.Pig
import net.minecraft.world.entity.monster.Strider
import net.minecraft.world.entity.vehicle.boat.AbstractBoat
import net.minecraft.world.phys.Vec3
import kotlin.math.sin
@Module.Info(
    name = "EntitySpeed",
    category = Module.Category.MOVEMENT,
    description = "Abuse client-sided movement to shape sound barrier breaking rideables"
)
object EntitySpeed : Module() {

    @Setting
    private var speed = 1.0

    @Setting
    private var antiStuck = true

    @Setting
    private var flight = false

    @Setting
    private var wobble = true

    @EventHandler
    private val updateListener = Listener<TickEvent.InGame>(
        {
            val player = it.player
            if (player.vehicle != null) {
                when (val riding = player.vehicle) {
                    is AbstractBoat, is Pig, is AbstractHorse, is Strider -> {
                        val input = player.input.movementInput

                        val movement = IEntity.movementInputToVelocity(
                            Vec3(input.x.toDouble(), 0.0, input.y.toDouble()),
                            speed.toFloat(),
                            player.yRot
                        ).add(0.0, riding.deltaMovement.y, 0.0)

                        riding.deltaMovement = movement

                        steerEntity(riding)
                    }
                }
            }
        }
    )

    @EventHandler
    var eventListener = Listener(
        EventHook<CanBeControlledEvent> { it.canBeSteered = true }
    )

    private fun steerEntity(entity: Entity) {
        val forward = mc.options.keyUp.isDown
        val left = mc.options.keyLeft.isDown
        val right = mc.options.keyRight.isDown
        val back = mc.options.keyDown.isDown
        val jump = mc.options.keyJump.isDown

        // make sure boat doesn't sink
        if (entity is AbstractBoat && !(forward && back) && flight) {
            EntityUtil.updateVelocityY(entity, 0.025)
        }

        if (!(forward || left || right || back || jump)) return

        if (!flight) {
            EntityUtil.updateVelocityY(entity, -0.4)
        } else {
            if (jump) {
                EntityUtil.updateVelocityY(entity, speed)
            } else if (forward || back) if (wobble) mc.player?.tickCount?.toDouble()
                ?.let { sin(it) } else 0.0.let {
                EntityUtil.updateVelocityY(
                    entity,
                    it
                )
            }
        }
        if (entity is Horse) {
            entity.yRot = mc.player?.yRot!!
        }
    }

    @EventHandler
    var renderListener =
        Listener<RenderGuiEvent>({
            val boat = boat ?: return@Listener
            boat.yRot = mc.player?.yRot!!
            boat.setInput(
                false,
                false,
                false,
                false
            ) // Make sure the boat doesn't turn etc (params: isLeftDown, isRightDown, isForwardDown, isBackDown)
        })

    private val boat: AbstractBoat?
        get() = if (mc.player?.vehicle != null && mc.player?.vehicle is AbstractBoat) mc.player?.vehicle as AbstractBoat? else null
}
