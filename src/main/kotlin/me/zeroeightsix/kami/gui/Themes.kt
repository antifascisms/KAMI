package me.zeroeightsix.kami.gui

import imgui.ImGui
import imgui.ImVec4
import imgui.flag.ImGuiCol
import imgui.ImVec4
object Themes {

    enum class Variants(val applyStyle: (Boolean) -> Unit) {
        CLASSIC({ resetSizes ->
            if (resetSizes) {
                resetSizes()
            }
            ImGui.styleColorsClassic()
        }),
        DARK({ resetSizes ->
            if (resetSizes) {
                resetSizes()
            }
            ImGui.styleColorsDark()
        }),
        LIGHT({ resetSizes ->
            if (resetSizes) {
                resetSizes()
            }
            ImGui.styleColorsLight()
        }),
        AQUA({ styleColorsAqua(it) }),
        INFERNO({ styleColorsInferno(it) }),
        CHERRY({ styleColorsCherry(it) })
    }

    private fun resetSizes() {
        with(ImGui.getStyle()) {
            windowRounding = 7f
            windowBorderSize = 1f
            frameRounding = 0f
            grabRounding = 0f
            childRounding = 0f
            frameBorderSize = 0f
        }
    }

    private fun styleColorsAqua(resetSizes: Boolean) {
        val colors = ImGui.getStyle().colors
        colors[ImGuiCol.Text] = ImVec4(0.80f, 0.78f, 0.78f, 1.00f)
        colors[ImGuiCol.TextDisabled] = ImVec4(0.39f, 0.39f, 0.39f, 1.00f)
        colors[ImGuiCol.WindowBg] = ImVec4(0.16f, 0.16f, 0.16f, 0.70f)
        colors[ImGuiCol.ChildBg] = ImVec4(0.00f, 0.00f, 0.00f, 0.00f)
        colors[ImGuiCol.PopupBg] = ImVec4(0.11f, 0.11f, 0.14f, 0.92f)
        colors[ImGuiCol.Border] = ImVec4(0.60f, 0.87f, 0.97f, 0.26f)
        colors[ImGuiCol.BorderShadow] = ImVec4(0.00f, 0.00f, 0.00f, 0.00f)
        colors[ImGuiCol.FrameBg] = ImVec4(0.63f, 0.50f, 0.50f, 0.12f)
        colors[ImGuiCol.FrameBgHovered] = ImVec4(0.69f, 0.59f, 0.59f, 0.12f)
        colors[ImGuiCol.FrameBgActive] = ImVec4(0.80f, 0.71f, 0.71f, 0.12f)
        colors[ImGuiCol.TitleBg] = ImVec4(0.45f, 0.85f, 0.99f, 0.62f)
        colors[ImGuiCol.TitleBgActive] = ImVec4(0.25f, 0.80f, 1.00f, 0.62f)
        colors[ImGuiCol.TitleBgCollapsed] = ImVec4(0.45f, 0.68f, 0.78f, 0.20f)
        colors[ImGuiCol.MenuBarBg] = ImVec4(0.35f, 0.54f, 0.61f, 0.62f)
        colors[ImGuiCol.ScrollbarBg] = ImVec4(0.20f, 0.30f, 0.27f, 0.60f)
        colors[ImGuiCol.ScrollbarGrab] = ImVec4(0.40f, 0.67f, 0.80f, 0.30f)
        colors[ImGuiCol.ScrollbarGrabHovered] = ImVec4(0.40f, 0.67f, 0.80f, 0.40f)
        colors[ImGuiCol.ScrollbarGrabActive] = ImVec4(0.39f, 0.69f, 0.80f, 0.60f)
        colors[ImGuiCol.CheckMark] = ImVec4(0.90f, 0.90f, 0.90f, 0.50f)
        colors[ImGuiCol.SliderGrab] = ImVec4(1.00f, 1.00f, 1.00f, 0.30f)
        colors[ImGuiCol.SliderGrabActive] = ImVec4(0.39f, 0.76f, 0.80f, 0.60f)
        colors[ImGuiCol.Button] = ImVec4(0.35f, 0.54f, 0.61f, 0.62f)
        colors[ImGuiCol.ButtonHovered] = ImVec4(0.43f, 0.62f, 0.69f, 0.62f)
        colors[ImGuiCol.ButtonActive] = ImVec4(0.31f, 0.64f, 0.76f, 0.62f)
        colors[ImGuiCol.Header] = ImVec4(0.14f, 0.53f, 0.67f, 0.62f)
        colors[ImGuiCol.HeaderHovered] = ImVec4(0.20f, 0.48f, 0.67f, 0.62f)
        colors[ImGuiCol.HeaderActive] = ImVec4(0.15f, 0.51f, 0.75f, 0.62f)
        colors[ImGuiCol.Separator] = ImVec4(0.50f, 0.50f, 0.50f, 0.60f)
        colors[ImGuiCol.SeparatorHovered] = ImVec4(0.60f, 0.60f, 0.70f, 1.00f)
        colors[ImGuiCol.SeparatorActive] = ImVec4(0.70f, 0.70f, 0.90f, 1.00f)
        colors[ImGuiCol.ResizeGrip] = ImVec4(1.00f, 1.00f, 1.00f, 0.16f)
        colors[ImGuiCol.ResizeGripHovered] = ImVec4(0.78f, 1.00f, 1.00f, 0.60f)
        colors[ImGuiCol.ResizeGripActive] = ImVec4(0.78f, 0.97f, 1.00f, 0.90f)
        colors[ImGuiCol.Tab] = ImVec4(0.14f, 0.53f, 0.67f, 0.62f)
        colors[ImGuiCol.TabHovered] = ImVec4(0.22f, 0.61f, 0.75f, 0.62f)
        colors[ImGuiCol.TabActive] = ImVec4(0.24f, 0.72f, 0.89f, 0.62f)
        colors[ImGuiCol.TabUnfocused] = ImVec4(0.10f, 0.36f, 0.46f, 0.62f)
        colors[ImGuiCol.TabUnfocusedActive] = ImVec4(0.13f, 0.46f, 0.58f, 0.62f)
        colors[ImGuiCol.PlotLines] = ImVec4(1.00f, 1.00f, 1.00f, 1.00f)
        colors[ImGuiCol.PlotLinesHovered] = ImVec4(0.90f, 0.70f, 0.00f, 1.00f)
        colors[ImGuiCol.PlotHistogram] = ImVec4(0.90f, 0.70f, 0.00f, 1.00f)
        colors[ImGuiCol.PlotHistogramHovered] = ImVec4(1.00f, 0.60f, 0.00f, 1.00f)
        colors[ImGuiCol.TextSelectedBg] = ImVec4(0.00f, 0.60f, 1.00f, 0.35f)
        colors[ImGuiCol.DragDropTarget] = ImVec4(1.00f, 1.00f, 0.00f, 0.90f)
        colors[ImGuiCol.NavHighlight] = ImVec4(0.45f, 0.45f, 0.90f, 0.80f)
        colors[ImGuiCol.NavWindowingHighlight] = ImVec4(1.00f, 1.00f, 1.00f, 0.70f)
        colors[ImGuiCol.NavWindowingDimBg] = ImVec4(0.80f, 0.80f, 0.80f, 0.20f)
        colors[ImGuiCol.ModalWindowDimBg] = ImVec4(0.20f, 0.20f, 0.20f, 0.35f)

        ImGui.getStyle().colors = colors
        if (resetSizes) {
            resetSizes()
            ImGui.getStyle().windowBorderSize = 0f
        }
    }

    private fun styleColorsInferno(resetSizes: Boolean) {
        val colors = ImGui.getStyle().colors
        colors[ImGuiCol.Text] = ImVec4(1.00f, 0.96f, 0.96f, 1.00f)
        colors[ImGuiCol.TextDisabled] = ImVec4(0.50f, 0.50f, 0.50f, 1.00f)
        colors[ImGuiCol.WindowBg] = ImVec4(0.08f, 0.08f, 0.08f, 0.94f)
        colors[ImGuiCol.ChildBg] = ImVec4(0.00f, 0.00f, 0.00f, 0.00f)
        colors[ImGuiCol.PopupBg] = ImVec4(0.08f, 0.08f, 0.08f, 0.94f)
        colors[ImGuiCol.Border] = ImVec4(0.48f, 0.37f, 0.37f, 0.28f)
        colors[ImGuiCol.BorderShadow] = ImVec4(0.00f, 0.00f, 0.00f, 0.00f)
        colors[ImGuiCol.FrameBg] = ImVec4(0.48f, 0.18f, 0.16f, 0.46f)
        colors[ImGuiCol.FrameBgHovered] = ImVec4(0.57f, 0.31f, 0.29f, 0.54f)
        colors[ImGuiCol.FrameBgActive] = ImVec4(0.64f, 0.42f, 0.40f, 0.54f)
        colors[ImGuiCol.TitleBg] = ImVec4(0.00f, 0.00f, 0.00f, 0.90f)
        colors[ImGuiCol.TitleBgActive] = ImVec4(0.48f, 0.19f, 0.16f, 0.88f)
        colors[ImGuiCol.TitleBgCollapsed] = ImVec4(0.00f, 0.00f, 0.00f, 0.51f)
        colors[ImGuiCol.MenuBarBg] = ImVec4(0.14f, 0.14f, 0.14f, 1.00f)
        colors[ImGuiCol.ScrollbarBg] = ImVec4(0.02f, 0.02f, 0.02f, 0.53f)
        colors[ImGuiCol.ScrollbarGrab] = ImVec4(0.31f, 0.31f, 0.31f, 1.00f)
        colors[ImGuiCol.ScrollbarGrabHovered] = ImVec4(0.41f, 0.41f, 0.41f, 1.00f)
        colors[ImGuiCol.ScrollbarGrabActive] = ImVec4(0.51f, 0.51f, 0.51f, 1.00f)
        colors[ImGuiCol.CheckMark] = ImVec4(0.63f, 0.39f, 0.34f, 1.00f)
        colors[ImGuiCol.SliderGrab] = ImVec4(0.63f, 0.39f, 0.34f, 1.00f)
        colors[ImGuiCol.SliderGrabActive] = ImVec4(0.73f, 0.30f, 0.27f, 1.00f)
        colors[ImGuiCol.Button] = ImVec4(0.54f, 0.28f, 0.26f, 0.54f)
        colors[ImGuiCol.ButtonHovered] = ImVec4(0.53f, 0.34f, 0.33f, 0.54f)
        colors[ImGuiCol.ButtonActive] = ImVec4(0.54f, 0.40f, 0.38f, 0.54f)
        colors[ImGuiCol.Header] = ImVec4(0.65f, 0.27f, 0.24f, 0.54f)
        colors[ImGuiCol.HeaderHovered] = ImVec4(0.74f, 0.35f, 0.32f, 0.54f)
        colors[ImGuiCol.HeaderActive] = ImVec4(0.66f, 0.34f, 0.31f, 0.54f)
        colors[ImGuiCol.Separator] = ImVec4(0.43f, 0.43f, 0.50f, 0.50f)
        colors[ImGuiCol.SeparatorHovered] = ImVec4(0.51f, 0.37f, 0.37f, 0.50f)
        colors[ImGuiCol.SeparatorActive] = ImVec4(0.57f, 0.25f, 0.25f, 1.00f)
        colors[ImGuiCol.ResizeGrip] = ImVec4(0.98f, 0.29f, 0.26f, 0.25f)
        colors[ImGuiCol.ResizeGripHovered] = ImVec4(0.98f, 0.51f, 0.49f, 0.25f)
        colors[ImGuiCol.ResizeGripActive] = ImVec4(0.75f, 0.20f, 0.18f, 0.25f)
        colors[ImGuiCol.Tab] = ImVec4(0.54f, 0.28f, 0.26f, 0.54f)
        colors[ImGuiCol.TabHovered] = ImVec4(0.69f, 0.33f, 0.31f, 0.54f)
        colors[ImGuiCol.TabActive] = ImVec4(0.63f, 0.18f, 0.14f, 0.54f)
        colors[ImGuiCol.TabUnfocused] = ImVec4(0.15f, 0.07f, 0.07f, 0.97f)
        colors[ImGuiCol.TabUnfocusedActive] = ImVec4(0.42f, 0.14f, 0.14f, 1.00f)
        colors[ImGuiCol.PlotLines] = ImVec4(0.61f, 0.61f, 0.61f, 1.00f)
        colors[ImGuiCol.PlotLinesHovered] = ImVec4(1.00f, 0.43f, 0.35f, 1.00f)
        colors[ImGuiCol.PlotHistogram] = ImVec4(0.90f, 0.70f, 0.00f, 1.00f)
        colors[ImGuiCol.PlotHistogramHovered] = ImVec4(1.00f, 0.60f, 0.00f, 1.00f)
        colors[ImGuiCol.TextSelectedBg] = ImVec4(0.98f, 0.26f, 0.26f, 0.35f)
        colors[ImGuiCol.DragDropTarget] = ImVec4(1.00f, 1.00f, 0.00f, 0.90f)
        colors[ImGuiCol.NavHighlight] = ImVec4(0.26f, 0.59f, 0.98f, 1.00f)
        colors[ImGuiCol.NavWindowingHighlight] = ImVec4(1.00f, 1.00f, 1.00f, 0.70f)
        colors[ImGuiCol.NavWindowingDimBg] = ImVec4(0.80f, 0.80f, 0.80f, 0.20f)
        colors[ImGuiCol.ModalWindowDimBg] = ImVec4(0.80f, 0.80f, 0.80f, 0.35f)

        ImGui.getStyle().colors = colors
        if (resetSizes) {
            resetSizes()
            with(ImGui.getStyle()) {
                windowRounding = 9f
                frameRounding = 4f
                grabRounding = 4f
                childRounding = 3f
                frameBorderSize = 1f
            }
        }
    }

    private fun styleColorsCherry(resetSizes: Boolean) {
        val colors = ImGui.getStyle().colors
        colors[ImGuiCol.Text] = ImVec4(0.86f, 0.93f, 0.89f, 0.78f)
        colors[ImGuiCol.TextDisabled] = ImVec4(0.86f, 0.93f, 0.89f, 0.28f)
        colors[ImGuiCol.WindowBg] = ImVec4(0.13f, 0.14f, 0.17f, 1.00f)
        colors[ImGuiCol.ChildBg] = ImVec4(0.20f, 0.22f, 0.27f, 0.58f)
        colors[ImGuiCol.PopupBg] = ImVec4(0.20f, 0.22f, 0.27f, 0.9f)
        colors[ImGuiCol.Border] = ImVec4(0.31f, 0.31f, 1.00f, 0.00f)
        colors[ImGuiCol.BorderShadow] = ImVec4(0.00f, 0.00f, 0.00f, 0.00f)
        colors[ImGuiCol.FrameBg] = ImVec4(0.20f, 0.22f, 0.27f, 1.00f)
        colors[ImGuiCol.FrameBgHovered] = ImVec4(0.46f, 0.12f, 0.30f, 0.78f)
        colors[ImGuiCol.FrameBgActive] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.TitleBg] = ImVec4(0.23f, 0.20f, 0.27f, 1.00f)
        colors[ImGuiCol.TitleBgActive] = ImVec4(0.50f, 0.08f, 0.26f, 1.00f)
        colors[ImGuiCol.TitleBgCollapsed] = ImVec4(0.20f, 0.22f, 0.27f, 0.75f)
        colors[ImGuiCol.MenuBarBg] = ImVec4(0.20f, 0.22f, 0.27f, 0.47f)
        colors[ImGuiCol.ScrollbarBg] = ImVec4(0.20f, 0.22f, 0.27f, 1.00f)
        colors[ImGuiCol.ScrollbarGrab] = ImVec4(0.09f, 0.15f, 0.16f, 1.00f)
        colors[ImGuiCol.ScrollbarGrabHovered] = ImVec4(0.46f, 0.12f, 0.30f, 0.78f)
        colors[ImGuiCol.ScrollbarGrabActive] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.CheckMark] = ImVec4(0.71f, 0.22f, 0.27f, 1.00f)
        colors[ImGuiCol.SliderGrab] = ImVec4(0.47f, 0.77f, 0.83f, 0.14f)
        colors[ImGuiCol.SliderGrabActive] = ImVec4(0.71f, 0.22f, 0.27f, 1.00f)
        colors[ImGuiCol.Button] = ImVec4(0.47f, 0.77f, 0.83f, 0.14f)
        colors[ImGuiCol.ButtonHovered] = ImVec4(0.46f, 0.12f, 0.30f, 0.86f)
        colors[ImGuiCol.ButtonActive] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.Header] = ImVec4(0.46f, 0.12f, 0.30f, 0.76f)
        colors[ImGuiCol.HeaderHovered] = ImVec4(0.46f, 0.12f, 0.30f, 0.86f)
        colors[ImGuiCol.HeaderActive] = ImVec4(0.50f, 0.08f, 0.26f, 1.00f)
        colors[ImGuiCol.Separator] = ImVec4(0.14f, 0.16f, 0.19f, 1.00f)
        colors[ImGuiCol.SeparatorHovered] = ImVec4(0.46f, 0.12f, 0.30f, 0.78f)
        colors[ImGuiCol.SeparatorActive] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.ResizeGrip] = ImVec4(0.47f, 0.77f, 0.83f, 0.04f)
        colors[ImGuiCol.ResizeGripHovered] = ImVec4(0.46f, 0.12f, 0.30f, 0.78f)
        colors[ImGuiCol.ResizeGripActive] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.PlotLines] = ImVec4(0.86f, 0.93f, 0.89f, 0.63f)
        colors[ImGuiCol.PlotLinesHovered] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.PlotHistogram] = ImVec4(0.86f, 0.93f, 0.89f, 0.63f)
        colors[ImGuiCol.PlotHistogramHovered] = ImVec4(0.46f, 0.12f, 0.30f, 1.00f)
        colors[ImGuiCol.TextSelectedBg] = ImVec4(0.46f, 0.12f, 0.30f, 0.43f)
        colors[ImGuiCol.Tab] = colors[ImGuiCol.TitleBgActive]
        colors[ImGuiCol.TabHovered] = colors[ImGuiCol.HeaderHovered]
        colors[ImGuiCol.TabActive] = colors[ImGuiCol.TitleBgActive]
        colors[ImGuiCol.TabUnfocused] = colors[ImGuiCol.TitleBg]
        colors[ImGuiCol.TabUnfocusedActive] = colors[ImGuiCol.TitleBg]
        colors[ImGuiCol.NavHighlight] = colors[ImGuiCol.HeaderHovered]
        colors[ImGuiCol.ModalWindowDimBg] = ImVec4(0.00f, 0.00f, 0.00f, 0.32f)
        // @formatter:on

        ImGui.getStyle().colors = colors
        if (resetSizes) {
            resetSizes()
        }
    }
}
