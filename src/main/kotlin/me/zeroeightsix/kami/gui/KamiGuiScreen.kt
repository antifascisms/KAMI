package me.zeroeightsix.kami.gui

import imgui.ImGui
import imgui.flag.ImGuiCol
import me.zeroeightsix.kami.feature.hidden.PrepHandler
import me.zeroeightsix.kami.gui.ImguiDSL.colorArrays
import me.zeroeightsix.kami.gui.ImguiDSL.wrapImBool
import me.zeroeightsix.kami.gui.widgets.EnabledWidgets
import me.zeroeightsix.kami.gui.windows.Settings
import me.zeroeightsix.kami.gui.windows.modules.Modules
import me.zeroeightsix.kami.gui.wizard.Wizard
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.text
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.GuiGraphicsExtractor
class KamiGuiScreen(private var parent: Screen? = null) : ImGuiScreen(net.minecraft.network.chat.Component.literal("Kami GUI")) {
    companion object {
        private val colourIndices = (0 until ImGuiCol.COUNT).toList()

        fun renderGui() {
            if (Settings.rainbowMode) {
                Themes.Variants.values()[Settings.styleIdx].applyStyle(false)
                val colours = ImGui.getStyle().colorArrays
                colourIndices.forEach { idx ->
                    val col = colours[idx]
                    val buf = FloatArray(3)
                    ImGui.colorConvertRGBtoHSV(floatArrayOf(col[0], col[1], col[2]), buf)
                    buf[0] = PrepHandler.getRainbowHue(buf[0].toDouble()).toFloat()
                    ImGui.colorConvertHSVtoRGB(buf, buf)
                    colours[idx] = floatArrayOf(buf[0], buf[1], buf[2], col[3])
                }
                ImGui.getStyle().colorArrays = colours
            }

            // Draw the main menu bar.
            MenuBar()
            // Debug window (theme, demo window)
            if (View.demoWindowVisible) {
                wrapImBool(View::demoWindowVisible) {
                    ImGui.showDemoWindow(it)
                }
            }
            // Draw all module windows
            Modules()
            // Draw the settings
            Settings()

            if (!EnabledWidgets.hideAll) {
                showWidgets()
            }
        }

        fun showWidgets(limitY: Boolean = true) {
            EnabledWidgets.widgets.removeAll {
                it.open && it.showWindow(limitY)
            }
        }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)

        KamiImgui.frame(graphics) {
            if (Wizard()) return@frame

            renderGui()
        }
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        // If we have a screen to return to, draw the background.
        // Usually parent will be nonnull if the GUI was opened from e.g. the title menu, so it would have no
        // background if this render doesn't happen.
        if (parent != null) super.extractBackground(graphics, mouseX, mouseY, a)
    }

    override fun onClose() {
        mc.gui.setScreen(this.parent)
    }
}
