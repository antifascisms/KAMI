package me.zeroeightsix.kami.gui

import com.google.common.io.ByteStreams
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import imgui.ImFont
import imgui.ImFontConfig
import imgui.ImDrawData
import imgui.ImGui
import imgui.flag.ImGuiBackendFlags
import imgui.flag.ImGuiConfigFlags
import imgui.flag.ImGuiKey
import imgui.type.ImInt
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Paths
import java.util.Stack
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.gui.windows.Settings
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.mixin.client.IGuiGraphicsExtractor
import me.zeroeightsix.kami.tryOrNull
import me.zeroeightsix.kami.util.Bind
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier
import com.mojang.renderpearl.api.textures.FilterMode
import kotlin.math.ceil
import kotlin.math.floor

/**
 * KAMI's imgui backend.
 *
 * Since 26.x Minecraft no longer uses GLFW (it uses SDL3) and renders through an abstraction which may be backed by
 * Vulkan or OpenGL, so the stock imgui-java GLFW/GL3 backends can't be used. Instead:
 *
 * * Input is fed from Minecraft's own input events (see [ImGuiScreen] and the keyboard/mouse mixins).
 * * Draw data is converted into GUI render states and submitted through [GuiGraphicsExtractor], so it is rendered by
 *   Minecraft's own GUI renderer with whichever graphics backend is in use.
 */
object KamiImgui {

    // Because the imgui bindings don't expose the internal char queue, we store the chars passed to imgui in here.
    // Anything pasted in by the clipboard will not appear in this queue.
    // It is cleared after each `frame` call.
    val charQueue = mutableListOf<Pair<Char, Int/*keycode*/>>()
    val keyQueue = mutableListOf<Bind.Code>()
    private val postDrawStack: Stack<(GuiGraphicsExtractor) -> Unit> = Stack()
    private const val INI_FILENAME = "kami-imgui.ini"

    val fonts = mutableMapOf<String, ImFont>()
    val fontNames = arrayOf("Minecraftia 12px", "Minecraftia 24px", "Default")

    private const val minecraftiaLocation = "/assets/kami/Minecraftia.ttf"
    private val FONT_TEXTURE_ID: Identifier = Identifier.fromNamespaceAndPath("kami", "imgui_font_atlas")

    private var initialised = false
    private var fontTexture: DynamicTexture? = null
    private var lastFrameNanos = 0L

    /** Whether a frame is being built right now. Nested calls to [frame] simply run inside the current frame. */
    private var inFrame = false

    fun init() {
        if (initialised) return
        initialised = true

        fun loadFontFromResources(filename: String): ByteArray? {
            return ByteStreams.toByteArray(javaClass.getResourceAsStream(filename) ?: return null)
        }

        fun addKamiFontFromTTF(bytes: ByteArray, sizePixels: Float, fontCfg: ImFontConfig): ImFont? {
            return ImGui.getIO().fonts.addFontFromMemoryTTF(bytes, sizePixels, fontCfg)
        }

        ImGui.createContext()

        val io = ImGui.getIO()
        io.iniFilename = INI_FILENAME
        io.backendPlatformName = "kami_minecraft"
        io.backendRendererName = "kami_minecraft_gui"
        io.addBackendFlags(ImGuiBackendFlags.RendererHasVtxOffset)
        tryOrNull {
            Files.createFile(Paths.get(INI_FILENAME))
            "Created imgui .ini file!"
        }?.let { KamiMod.log.info(it) }

        fun fontCfg(block: ImFontConfig.() -> Unit): ImFontConfig {
            val fontCfg = ImFontConfig()
            fontCfg.block()
            return fontCfg
        }

        loadFontFromResources(minecraftiaLocation)?.let { bytes ->
            for (size in arrayOf(12, 24)) {
                addKamiFontFromTTF(
                    bytes,
                    size.toFloat(),
                    fontCfg {
                        oversampleH = 1
                        oversampleV = 1
                        pixelSnapH = true
                    }
                )?.let {
                    fonts["Minecraftia ${size}px"] = it
                }
            }
        }

        io.fonts.addFontDefault()?.let {
            fonts["Default"] = it
        }
        uploadFontAtlas()

        Themes.Variants.values()[Settings.styleIdx].applyStyle(true)
        val defaultFontName = fontNames.getOrElse(Settings.font) { fontNames.first() }
        io.setFontDefault(fonts[defaultFontName])

        io.addConfigFlags(ImGuiConfigFlags.DockingEnable)
        // Mouse input is only accepted while an ImGuiScreen is open.
        io.addConfigFlags(ImGuiConfigFlags.NoMouse)
    }

    private fun uploadFontAtlas() {
        val atlas = ImGui.getIO().fonts
        atlas.build()
        val w = ImInt()
        val h = ImInt()
        val pixels = atlas.getTexDataAsRGBA32(w, h).order(ByteOrder.nativeOrder())
        val image = NativeImage(w.get(), h.get(), false)
        for (y in 0 until h.get()) {
            for (x in 0 until w.get()) {
                val i = (y * w.get() + x) * 4
                val r = pixels.get(i).toInt() and 0xFF
                val g = pixels.get(i + 1).toInt() and 0xFF
                val b = pixels.get(i + 2).toInt() and 0xFF
                val a = pixels.get(i + 3).toInt() and 0xFF
                image.setPixel(x, y, (a shl 24) or (r shl 16) or (g shl 8) or b)
            }
        }
        val texture = DynamicTexture({ "KAMI imgui font atlas" }, image)
        mc.textureManager.register(FONT_TEXTURE_ID, texture)
        fontTexture = texture
        atlas.setTexID(FONT_TEXTURE_ID_LONG)
        atlas.clearTexData()
    }

    private const val FONT_TEXTURE_ID_LONG = 1L

    /**
     * Builds one imgui frame with [block], and submits it to [graphics].
     */
    internal fun frame(graphics: GuiGraphicsExtractor, block: () -> Unit) {
        if (!initialised) return
        if (inFrame) {
            block()
            return
        }
        inFrame = true
        newFrame()
        ImGui.newFrame()

        try {
            block()
        } finally {
            ImGui.render()
            submitDrawData(graphics)
            inFrame = false
            if (postDrawStack.isNotEmpty()) {
                graphics.nextStratum()
                while (postDrawStack.isNotEmpty()) {
                    postDrawStack.pop()(graphics)
                }
            }
            charQueue.clear()
            keyQueue.clear()
        }
    }

    private fun newFrame() {
        val io = ImGui.getIO()
        val window = mc.window
        val fbW = window.width.toFloat()
        val fbH = window.height.toFloat()
        io.setDisplaySize(fbW, fbH)
        io.setDisplayFramebufferScale(1f, 1f)

        val now = System.nanoTime()
        io.deltaTime = if (lastFrameNanos == 0L) 1f / 60f else ((now - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceAtLeast(1e-5f)
        lastFrameNanos = now

        // Mouse position, in framebuffer pixels
        val screenW = window.screenWidth.toDouble().coerceAtLeast(1.0)
        val screenH = window.screenHeight.toDouble().coerceAtLeast(1.0)
        val mx = mc.mouseHandler.xpos() * fbW / screenW
        val my = mc.mouseHandler.ypos() * fbH / screenH
        io.addMousePosEvent(mx.toFloat(), my.toFloat())

        // Modifiers
        io.addKeyEvent(ImGuiKey.ModCtrl, isDown(InputConstants.KEY_LCONTROL) || isDown(InputConstants.KEY_RCONTROL))
        io.addKeyEvent(ImGuiKey.ModShift, isDown(InputConstants.KEY_LSHIFT) || isDown(InputConstants.KEY_RSHIFT))
        io.addKeyEvent(ImGuiKey.ModAlt, isDown(InputConstants.KEY_LALT) || isDown(InputConstants.KEY_RALT))
        io.addKeyEvent(ImGuiKey.ModSuper, isDown(InputConstants.KEY_LGUI) || isDown(InputConstants.KEY_RGUI))
    }

    private fun isDown(key: Int) = tryOrNull { InputConstants.isKeyDown(key) } ?: false

    private class ImguiElement(
        private val pipeline: RenderPipeline,
        private val textureSetup: TextureSetup,
        private val vertices: FloatArray, // x, y, u, v per vertex
        private val colours: IntArray, // ARGB per vertex
        private val indices: IntArray,
        private val scissor: ScreenRectangle?,
        private val bounds: ScreenRectangle?
    ) : GuiElementRenderState {
        override fun buildVertices(vertexConsumer: VertexConsumer) {
            // GUI pipelines draw quads; emit each triangle as a degenerate quad (a, b, c, c).
            // The GUI pipelines cull back faces. Vanilla emits GUI quads as (x0,y0),(x0,y1),(x1,y1),(x1,y0), i.e. with a
            // negative screen-space (y-down) cross product, while imgui's winding varies per triangle (most of its fills
            // come out the other way round), so normalise every triangle to vanilla's front-facing winding.
            var i = 0
            while (i + 2 < indices.size) {
                val a = indices[i]
                var b = indices[i + 1]
                var c = indices[i + 2]
                val ax = vertices[a * 4]
                val ay = vertices[a * 4 + 1]
                val cross = (vertices[b * 4] - ax) * (vertices[c * 4 + 1] - ay) - (vertices[b * 4 + 1] - ay) * (vertices[c * 4] - ax)
                if (cross > 0f) {
                    val t = b; b = c; c = t
                }
                vertex(vertexConsumer, a)
                vertex(vertexConsumer, b)
                vertex(vertexConsumer, c)
                vertex(vertexConsumer, c)
                i += 3
            }
        }

        private fun vertex(consumer: VertexConsumer, idx: Int) {
            val o = idx * 4
            consumer.addVertex(vertices[o], vertices[o + 1], 0f)
                .setUv(vertices[o + 2], vertices[o + 3])
                .setColor(colours[idx])
        }

        override fun pipeline() = pipeline
        override fun textureSetup() = textureSetup
        override fun scissorArea() = scissor
        override fun bounds() = bounds
    }

    private fun submitDrawData(graphics: GuiGraphicsExtractor) {
        val drawData = ImGui.getDrawData() ?: return
        if (drawData.cmdListsCount <= 0) return
        val texture = fontTexture ?: return
        val textureSetup = TextureSetup.singleTexture(
            texture.textureView,
            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
        )
        val scale = mc.window.guiScale.toFloat().coerceAtLeast(1f)
        val inv = 1f / scale
        val clipOffX = drawData.displayPosX
        val clipOffY = drawData.displayPosY
        val renderState = (graphics as IGuiGraphicsExtractor).guiRenderState
        val guiW = graphics.guiWidth()
        val guiH = graphics.guiHeight()
        val vertSize = ImDrawData.sizeOfImDrawVert()
        val idxSize = ImDrawData.sizeOfImDrawIdx()

        for (n in 0 until drawData.cmdListsCount) {
            // Note: imgui-java hands out ONE shared static buffer for both vertex and index data,
            // so the vertices must be fully read before the index buffer is requested.
            val vtxCount = drawData.getCmdListVtxBufferSize(n)
            val vtx = drawData.getCmdListVtxBufferData(n).order(ByteOrder.nativeOrder())

            // ImDrawVert: pos (2f), uv (2f), col (u32 ABGR)
            val verts = FloatArray(vtxCount * 4)
            val cols = IntArray(vtxCount)
            for (v in 0 until vtxCount) {
                val base = v * vertSize
                verts[v * 4] = vtx.getFloat(base) * inv
                verts[v * 4 + 1] = vtx.getFloat(base + 4) * inv
                verts[v * 4 + 2] = vtx.getFloat(base + 8)
                verts[v * 4 + 3] = vtx.getFloat(base + 12)
                val abgr = vtx.getInt(base + 16)
                val r = abgr and 0xFF
                val g = (abgr shr 8) and 0xFF
                val b = (abgr shr 16) and 0xFF
                val a = (abgr ushr 24) and 0xFF
                cols[v] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }

            val idxCount = drawData.getCmdListIdxBufferSize(n)
            val idx = drawData.getCmdListIdxBufferData(n).order(ByteOrder.nativeOrder())
            val allIndices = IntArray(idxCount) {
                if (idxSize == 4) idx.getInt(it * 4) else idx.getShort(it * 2).toInt() and 0xFFFF
            }

            for (cmd in 0 until drawData.getCmdListCmdBufferSize(n)) {
                val elemCount = drawData.getCmdListCmdBufferElemCount(n, cmd)
                if (elemCount == 0) continue
                val clip = drawData.getCmdListCmdBufferClipRect(n, cmd)
                val x0 = floor((clip.x - clipOffX) * inv).toInt().coerceIn(0, guiW)
                val y0 = floor((clip.y - clipOffY) * inv).toInt().coerceIn(0, guiH)
                val x1 = ceil((clip.z - clipOffX) * inv).toInt().coerceIn(0, guiW)
                val y1 = ceil((clip.w - clipOffY) * inv).toInt().coerceIn(0, guiH)
                if (x1 <= x0 || y1 <= y0) continue
                val rect = ScreenRectangle(x0, y0, x1 - x0, y1 - y0)

                val idxOffset = drawData.getCmdListCmdBufferIdxOffset(n, cmd)
                val vtxOffset = drawData.getCmdListCmdBufferVtxOffset(n, cmd)
                val indices = IntArray(elemCount) { allIndices[idxOffset + it] + vtxOffset }
                renderState.addGuiElement(
                    ImguiElement(RenderPipelines.GUI_TEXTURED, textureSetup, verts, cols, indices, rect, rect)
                )
            }
        }
    }

    fun postDraw(block: (GuiGraphicsExtractor) -> Unit) {
        postDrawStack.push(block)
    }

    // --- Input, fed from Minecraft's input events ---

    fun mouseScroll(horizontal: Double, vertical: Double) {
        if (!initialised) return
        ImGui.getIO().addMouseWheelEvent(horizontal.toFloat(), vertical.toFloat())
    }

    fun mouseButton(button: Int, down: Boolean) {
        if (!initialised) return
        // Minecraft (SDL) buttons: 1 left, 2 middle, 3 right. imgui: 0 left, 1 right, 2 middle.
        val imguiButton = when (button) {
            InputConstants.MOUSE_BUTTON_LEFT -> 0
            InputConstants.MOUSE_BUTTON_RIGHT -> 1
            InputConstants.MOUSE_BUTTON_MIDDLE -> 2
            else -> button - 1
        }
        if (imguiButton in 0..4) ImGui.getIO().addMouseButtonEvent(imguiButton, down)
    }

    fun key(key: Int, down: Boolean) {
        if (!initialised) return
        val imguiKey = keyMap[key] ?: return
        ImGui.getIO().addKeyEvent(imguiKey, down)
    }

    fun char(codepoint: Int) {
        if (!initialised) return
        ImGui.getIO().addInputCharacter(codepoint)
    }

    private val keyMap: Map<Int, Int> by lazy {
        val m = HashMap<Int, Int>()
        with(InputConstants::class.java) {
            // Letters and digits
            for (c in 'A'..'Z') m[getField("KEY_$c").getInt(null)] = ImGuiKey::class.java.getField("$c").getInt(null)
            for (d in 0..9) {
                m[getField("KEY_$d").getInt(null)] = ImGuiKey::class.java.getField("_$d").getInt(null)
                m[getField("KEY_NUMPAD$d").getInt(null)] = ImGuiKey::class.java.getField("Keypad$d").getInt(null)
            }
            for (f in 1..12) m[getField("KEY_F$f").getInt(null)] = ImGuiKey::class.java.getField("F$f").getInt(null)
        }
        m[InputConstants.KEY_TAB] = ImGuiKey.Tab
        m[InputConstants.KEY_LEFT] = ImGuiKey.LeftArrow
        m[InputConstants.KEY_RIGHT] = ImGuiKey.RightArrow
        m[InputConstants.KEY_UP] = ImGuiKey.UpArrow
        m[InputConstants.KEY_DOWN] = ImGuiKey.DownArrow
        m[InputConstants.KEY_PAGEUP] = ImGuiKey.PageUp
        m[InputConstants.KEY_PAGEDOWN] = ImGuiKey.PageDown
        m[InputConstants.KEY_HOME] = ImGuiKey.Home
        m[InputConstants.KEY_END] = ImGuiKey.End
        m[InputConstants.KEY_INSERT] = ImGuiKey.Insert
        m[InputConstants.KEY_DELETE] = ImGuiKey.Delete
        m[InputConstants.KEY_BACKSPACE] = ImGuiKey.Backspace
        m[InputConstants.KEY_SPACE] = ImGuiKey.Space
        m[InputConstants.KEY_RETURN] = ImGuiKey.Enter
        m[InputConstants.KEY_NUMPADENTER] = ImGuiKey.KeypadEnter
        m[InputConstants.KEY_ESCAPE] = ImGuiKey.Escape
        m[InputConstants.KEY_LCONTROL] = ImGuiKey.LeftCtrl
        m[InputConstants.KEY_RCONTROL] = ImGuiKey.RightCtrl
        m[InputConstants.KEY_LSHIFT] = ImGuiKey.LeftShift
        m[InputConstants.KEY_RSHIFT] = ImGuiKey.RightShift
        m[InputConstants.KEY_LALT] = ImGuiKey.LeftAlt
        m[InputConstants.KEY_RALT] = ImGuiKey.RightAlt
        m[InputConstants.KEY_LGUI] = ImGuiKey.LeftSuper
        m[InputConstants.KEY_RGUI] = ImGuiKey.RightSuper
        m[InputConstants.KEY_APOSTROPHE] = ImGuiKey.Apostrophe
        m[InputConstants.KEY_COMMA] = ImGuiKey.Comma
        m[InputConstants.KEY_MINUS] = ImGuiKey.Minus
        m[InputConstants.KEY_PERIOD] = ImGuiKey.Period
        m[InputConstants.KEY_SLASH] = ImGuiKey.Slash
        m[InputConstants.KEY_SEMICOLON] = ImGuiKey.Semicolon
        m[InputConstants.KEY_EQUALS] = ImGuiKey.Equal
        m[InputConstants.KEY_LBRACKET] = ImGuiKey.LeftBracket
        m[InputConstants.KEY_BACKSLASH] = ImGuiKey.Backslash
        m[InputConstants.KEY_RBRACKET] = ImGuiKey.RightBracket
        m[InputConstants.KEY_GRAVE] = ImGuiKey.GraveAccent
        m[InputConstants.KEY_CAPSLOCK] = ImGuiKey.CapsLock
        m
    }
}
