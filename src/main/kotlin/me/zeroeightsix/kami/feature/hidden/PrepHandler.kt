package me.zeroeightsix.kami.feature.hidden

import java.awt.Color
import me.zero.alpine.event.EventPriority
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.EventHook
import me.zero.alpine.listener.Listenable
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.event.DisplaySizeChangedEvent
import me.zeroeightsix.kami.event.RenderEvent
import me.zeroeightsix.kami.event.RenderGuiEvent
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.feature.Feature
import me.zeroeightsix.kami.feature.FindFeature
import me.zeroeightsix.kami.gui.ImGuiScreen
import me.zeroeightsix.kami.gui.KamiHud.renderHud
import me.zeroeightsix.kami.gui.windows.Settings
import me.zeroeightsix.kami.gui.windows.Settings.rainbowBrightness
import me.zeroeightsix.kami.gui.windows.Settings.rainbowSaturation
import me.zeroeightsix.kami.gui.windows.Settings.rainbowSpeed
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.Wrapper
@FindFeature
object PrepHandler : Feature, Listenable {

    override var name = "PrepHandler"
    override var hidden = true

    private var displayWidth = 0
    private var displayHeight = 0

    override fun init() {
        super.init()
        KamiMod.EVENT_BUS.subscribe(this)
    }

    @EventHandler
    private val clientTickListener = Listener(EventHook<TickEvent.InGame> { update() })

    @EventHandler
    private val clientTickListener2 = Listener(EventHook<TickEvent.OutOfGame> { update() })

    fun getRainbowHue(offset: Double = 0.0) = ((System.currentTimeMillis() * rainbowSpeed * 0.0005) + offset) % 360

    private fun update() {
        if (mc.window.width != displayWidth || mc.window.height != displayHeight) {
            KamiMod.EVENT_BUS.post(DisplaySizeChangedEvent())
            displayWidth = mc.window.width
            displayHeight = mc.window.height
        }
        val hue = getRainbowHue()
        KamiMod.rainbow = Colour.fromARGB(
            Color.HSBtoRGB(
                hue.toFloat(),
                rainbowSaturation,
                rainbowBrightness
            )
        )
    }

    @EventHandler
    var hudEventListener =
        Listener(
            EventHook<RenderGuiEvent> {
                if (Wrapper.getMinecraft().gui.screen() !is ImGuiScreen && (Settings.hudWithDebug || !Wrapper.getMinecraft().debugOverlay.showDebugScreen())) {
                    renderHud(it.graphics)
                }
            },
            EventPriority.HIGHEST
        )

    @EventHandler
    private val preWorldListener =
        Listener(
            EventHook<RenderEvent.World> {
                net.minecraft.util.profiling.Profiler.get().push("kami")
            },
            EventPriority.HIGHEST
        )

    @EventHandler
    var postWorldListener =
        Listener(
            EventHook<RenderEvent.World> {
                net.minecraft.util.profiling.Profiler.get().pop()
            },
            EventPriority.LOWEST
        )
}
