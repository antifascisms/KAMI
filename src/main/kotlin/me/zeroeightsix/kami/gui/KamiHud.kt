package me.zeroeightsix.kami.gui

import me.zeroeightsix.kami.gui.widgets.EnabledWidgets
import me.zeroeightsix.kami.gui.widgets.PinnableWidget
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.tempSet
import net.minecraft.client.gui.GuiGraphicsExtractor
object KamiHud {

    fun renderHud(graphics: GuiGraphicsExtractor) {
        if (mc.gui.hud.isHidden) return
        if (mc.gui.screen() is KamiGuiScreen) return
        KamiImgui.frame(graphics) {
            if (!EnabledWidgets.hideAll) {
                PinnableWidget.Companion::drawFadedBackground.tempSet(false) {
                    EnabledWidgets.widgets.removeAll { widget ->
                        widget.open && widget.pinned && widget.showWindow(false)
                    }
                }
            }
        }
    }

    fun getScale() = mc.window.guiScale.toFloat()
}
