package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.event.RenderEvent
import me.zeroeightsix.kami.getInterpolatedPos
import me.zeroeightsix.kami.target.EntityCategory
import me.zeroeightsix.kami.target.EntitySupplier
import net.minecraft.gizmos.Gizmos

@Module.Info(
    name = "Tracers",
    description = "Draws lines to other living entities",
    category = Module.Category.RENDER
)
object Tracers : Module() {

    @Setting
    private var targets = EntitySupplier(
        mapOf(
            EntityCategory.ALL_PLAYERS to Colour.WHITE
        ),
        mapOf()
    )

    @Setting
    private var range = 200.0

    @Setting
    private var thickness: @Setting.Constrain.Range(
        min = 0.1,
        max = 8.0,
        step = 0.1
    ) Float = 1.5f

    @EventHandler
    private val worldListener = Listener<RenderEvent.World>({ event ->
        val player = mc.player ?: return@Listener
        val delta = event.tickDelta

        // Start just in front of the eyes, so the line appears to come from the crosshair
        val eyes = player.getEyePosition(delta).add(player.getViewVector(delta).scale(0.5))

        targets.targets
            .filter { (entity, _) -> player.distanceTo(entity) < range }
            .forEach { (entity, c) ->
                val pos = entity.getInterpolatedPos(delta)
                val colour = c.asARGB()
                Gizmos.line(eyes, pos, colour, thickness).setAlwaysOnTop()
                Gizmos.line(pos, pos.add(0.0, entity.getEyeHeight(entity.pose).toDouble(), 0.0), colour, thickness)
                    .setAlwaysOnTop()
            }
    })
}
