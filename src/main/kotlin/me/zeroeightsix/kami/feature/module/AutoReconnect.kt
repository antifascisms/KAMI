package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.ScreenEvent
import me.zeroeightsix.kami.event.ScreenEvent.Displayed
import me.zeroeightsix.kami.mixin.client.IDisconnectedScreen
import net.minecraft.client.gui.screens.ConnectScreen
import net.minecraft.client.gui.screens.DisconnectedScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.multiplayer.resolver.ServerAddress
import kotlin.math.floor
@Module.Info(
    name = "AutoReconnect",
    description = "Automatically reconnects after being disconnected",
    category = Module.Category.MISC,
    alwaysListening = true
)
object AutoReconnect : Module() {

    private var cServer: ServerData? = null

    @Setting
    private var seconds: @Setting.Constrain.Range(
        min = 0.0, /* TODO: Remove when kotlin bug fixed */
        max = java.lang.Double.POSITIVE_INFINITY,
        step = java.lang.Double.MIN_VALUE
    ) Int = 5

    @EventHandler
    val closedListener =
        Listener(
            { event: ScreenEvent.Closed ->
                if (event.screen is ConnectScreen) cServer =
                    mc.currentServer
            }
        )

    @EventHandler
    val displayedListener = Listener(
        { event: Displayed ->
            if (enabled && event.screen is DisconnectedScreen && event.screen !is KamiDisconnectedScreen && (cServer != null || mc.currentServer != null)) event.screen =
                KamiDisconnectedScreen(event.screen as DisconnectedScreen)
        }
    )

    private class KamiDisconnectedScreen(disconnected: DisconnectedScreen) : DisconnectedScreen(
        (disconnected as IDisconnectedScreen).parent,
        disconnected.title,
        (disconnected as IDisconnectedScreen).details
    ) {
        private val parent: Screen = (disconnected as IDisconnectedScreen).parent
        var millis = seconds.toLong() * 1000
        var cTime: Long = System.currentTimeMillis()

        override fun tick() {
            if (millis <= 0) {
                val server = cServer ?: mc.currentServer ?: return
                ConnectScreen.startConnecting(parent, mc, ServerAddress.parseString(server.ip), server, false, null)
            }
        }

        override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
            super.extractRenderState(graphics, mouseX, mouseY, a)
            val now = System.currentTimeMillis()
            millis -= (now - cTime).toInt()
            cTime = now
            val s = "Reconnecting in " + 0.0.coerceAtLeast(floor(millis.toDouble() / 100) / 10) + "s"
            graphics.text(font, s, width / 2 - font.width(s) / 2, height - 16, -1, true)
        }
    }
}
