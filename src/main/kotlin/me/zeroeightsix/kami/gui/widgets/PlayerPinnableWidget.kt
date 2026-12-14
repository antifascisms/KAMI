package me.zeroeightsix.kami.gui.widgets

import imgui.ImGui
import me.zeroeightsix.kami.gui.ImguiDSL.wrapSingleFloatArray
import me.zeroeightsix.kami.gui.KamiGuiScreen
import me.zeroeightsix.kami.gui.KamiHud
import me.zeroeightsix.kami.gui.KamiImgui
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.setting.GenerateType
import net.minecraft.client.gui.screens.inventory.InventoryScreen
@GenerateType
class PlayerPinnableWidget(
    name: String,
    position: Position = Position.TOP_LEFT,
    open: Boolean = true,
    var size: Float = 30f,
    pinned: Boolean = true,
    background: Boolean = false
) : PinnableWidget(name, position, open, pinned, background) {
    private var tempSize = size

    @Transient
    private var height = 0f

    override fun preWindow() {
        val scale = KamiHud.getScale()
        height = size * (
            mc.player?.bbHeight
                ?: 1
            ).toFloat() * scale * 1.1f // Extra margin because the player doesn't always fit inside
        ImGui.setNextWindowSize(size * scale, height)
    }

    override fun fillWindow() {
        val guiOpen = mc.gui.screen() is KamiGuiScreen

        if (!guiOpen) {
            val posX = ImGui.getWindowPosX() + (ImGui.getWindowWidth() * 0.5f)
            val posY = ImGui.getWindowPosY() + ImGui.getWindowHeight()
            val windowWidth = ImGui.getWindowWidth()
            val windowHeight = ImGui.getWindowHeight()
            KamiImgui.postDraw { graphics ->
                val player = mc.player ?: return@postDraw
                val scale = KamiHud.getScale()
                val halfWidth = windowWidth / scale / 2f
                val x0 = (posX / scale - halfWidth).toInt()
                val x1 = (posX / scale + halfWidth).toInt()
                val y1 = (posY / scale).toInt()
                val y0 = (y1 - windowHeight / scale).toInt()
                // Mouse at the centre so the player faces straight ahead
                InventoryScreen.extractEntityInInventoryFollowsMouse(
                    graphics, x0, y0, x1, y1, this.size.toInt(),
                    if (player.isFallFlying) -player.bbHeight / 2f else 0f,
                    (x0 + x1) / 2f, (y0 + y1) / 2f,
                    player
                )
            }
        } else {
            ImGui.setNextItemWidth(-1f)
            wrapSingleFloatArray(::tempSize) {
                ImGui.vSliderFloat(
                    "Size",
                    24.0f, height - ImGui.getStyle().windowPaddingX * 2,
                    it,
                    10f,
                    60f,
                    "%.0f"
                )
            }
            if (!ImGui.isItemActive() && tempSize != size) {
                size = tempSize
            }
        }
    }
}
