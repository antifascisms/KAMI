@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Listener
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.event.RenderEvent
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.setting.SettingVisibility
import net.minecraft.gizmos.Gizmos
import net.minecraft.world.phys.Vec3
import me.zero.alpine.listener.Listener as AlpineListener
import java.lang.Boolean as JavaBoolean

@Module.Info(
    name = "Breadcrumbs",
    description = "Show a trail of where the player has been",
    category = Module.Category.RENDER
)
object Breadcrumbs : Module() {

    @Setting(comment = "Clear the trail when the module is disabled")
    var clearOnDisable = true

    @Setting(comment = "Track trail even when the module is disabled")
    @SettingVisibility.Method("showTrackDisabled")
    var trackWhenDisabled = false

    @Setting(comment = "Draws the breadcrumbs line dashed")
    var dashedLine = true

    @Setting
    var colour = Colour(1f, 0.86f, 0.2f, 0.2f)

    @Setting(comment = "The minimal distance between points")
    var fineness: @Setting.Constrain.Range(min = 0.1, max = 10.0, step = 0.1) Double = 0.1

    @Setting(comment = "Maximum number of points kept; the oldest are dropped first")
    var maxPoints: @Setting.Constrain.Range(min = 100.0, max = 50000.0, step = 100.0) Int = 10000

    @Suppress("unused")
    fun showTrackDisabled() = !clearOnDisable

    private val positions = ArrayDeque<Vec3>()

    @Listener("TrackWhenDisabled")
    fun onTrackWhenDisabledChanged(old: JavaBoolean?, new: JavaBoolean?) {
        alwaysListening = new!!.booleanValue()
    }

    override fun onDisable() {
        if (clearOnDisable) positions.clear()
    }

    @EventHandler
    val tickListener = AlpineListener({ event: TickEvent.InGame ->
        val pos = event.player.position()
        if (positions.lastOrNull()?.distanceToSqr(pos)?.let { it < fineness * fineness } == true) return@AlpineListener
        positions.addLast(pos)
        while (positions.size > maxPoints) positions.removeFirst()
    })

    @EventHandler
    val renderListener = AlpineListener({ _: RenderEvent.World ->
        if (!enabled || positions.size < 2) return@AlpineListener
        val argb = colour.asARGB()
        // Dashed lines only draw every other segment
        val step = if (dashedLine) 2 else 1
        var i = 0
        while (i + 1 < positions.size) {
            Gizmos.line(positions[i], positions[i + 1], argb)
            i += step
        }
    })
}
