package me.zeroeightsix.kami.gui

import imgui.ImGui
import imgui.flag.ImGuiConfigFlags
import me.zeroeightsix.kami.gui.ImguiDSL.without
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.Bind
import net.minecraft.client.gui.screens.Screen
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW
/**
 * class for a screen for which input should be handled.
 * includes callback handlers
 */
abstract class ImGuiScreen(title: Component) : Screen(title) {

    override fun onClose() {
        ImGui.getIO().configFlags = ImGui.getIO().configFlags or ImGuiConfigFlags.NoMouse
        super.onClose()
    }

    override fun init() {
        super.init()
        ImGui.getIO().configFlags = ImGui.getIO().configFlags without ImGuiConfigFlags.NoMouse
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        val returned = super.keyPressed(keyCode, scanCode, modifiers)
        if (!returned) {
            KamiImgui.imguiGlfw.keyCallback(mc.window.window, keyCode, scanCode, GLFW.GLFW_PRESS, modifiers)

            KamiImgui.keyQueue.add(Bind.Code(InputConstants.getKey(keyCode, scanCode)))
        }
        return returned
    }

    override fun keyReleased(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        val returned = super.keyReleased(keyCode, scanCode, modifiers)
        if (!returned) {
            KamiImgui.imguiGlfw.keyCallback(mc.window.window, keyCode, scanCode, GLFW.GLFW_RELEASE, modifiers)
        }
        return returned
    }

    override fun charTyped(chr: Char, keyCode: Int): Boolean {
        val returned = super.charTyped(chr, keyCode)
        if (!returned) {
            KamiImgui.imguiGlfw.charCallback(mc.window.window, chr.toInt())
            KamiImgui.charQueue.add(chr to keyCode)
        }
        return returned
    }
}