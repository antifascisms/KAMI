package me.zeroeightsix.kami.gui

import imgui.ImGui
import imgui.flag.ImGuiConfigFlags
import me.zeroeightsix.kami.gui.ImguiDSL.without
import me.zeroeightsix.kami.util.Bind
import net.minecraft.client.gui.screens.Screen
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

/**
 * class for a screen for which input should be handled.
 * Forwards Minecraft's input events to imgui.
 */
abstract class ImGuiScreen(title: Component) : Screen(title) {

    override fun onClose() {
        ImGui.getIO().configFlags = ImGui.getIO().configFlags or ImGuiConfigFlags.NoMouse
        super.onClose()
    }

    override fun removed() {
        ImGui.getIO().configFlags = ImGui.getIO().configFlags or ImGuiConfigFlags.NoMouse
        super.removed()
    }

    override fun init() {
        super.init()
        ImGui.getIO().configFlags = ImGui.getIO().configFlags without ImGuiConfigFlags.NoMouse
    }

    override fun isPauseScreen() = false

    override fun keyPressed(event: KeyEvent): Boolean {
        val returned = super.keyPressed(event)
        if (!returned) {
            KamiImgui.key(event.key(), true)
            KamiImgui.keyQueue.add(Bind.Code(InputConstants.getKey(event)))
        }
        return returned
    }

    override fun keyReleased(event: KeyEvent): Boolean {
        val returned = super.keyReleased(event)
        KamiImgui.key(event.key(), false)
        return returned
    }

    override fun charTyped(event: CharacterEvent): Boolean {
        val returned = super.charTyped(event)
        if (!returned) {
            KamiImgui.char(event.codepoint())
            if (Character.isBmpCodePoint(event.codepoint())) {
                KamiImgui.charQueue.add(event.codepoint().toChar() to 0)
            }
        }
        return returned
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        KamiImgui.mouseButton(event.button(), true)
        return super.mouseClicked(event, doubleClick)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        KamiImgui.mouseButton(event.button(), false)
        return super.mouseReleased(event)
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {
        KamiImgui.mouseScroll(scrollX, scrollY)
        return super.mouseScrolled(x, y, scrollX, scrollY)
    }
}
