package me.zeroeightsix.kami.world

import me.zeroeightsix.kami.mc
import net.minecraft.client.Minecraft.IS_SYSTEM_MAC
import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.RenderStateShard
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.minecraft.client.renderer.texture.TextureAtlas
import org.lwjgl.opengl.GL11
object KamiRenderLayers {
    private val smoothModel = RenderStateShard.ShadeModelStateShard(true)
    private val disableLightmap = RenderStateShard.LightmapStateShard(false)
    private val mipmapTexture = RenderStateShard.TextureStateShard(TextureAtlas.BLOCK_ATLAS_TEXTURE, false, true)

    @Suppress("INACCESSIBLE_TYPE")
    val solidFiltered: RenderType = RenderType.of(
        "kami_solid_filtered",
        DefaultVertexFormat.BLOCK,
        GL11.GL_QUADS,
        2097152 / 2,
        true,
        false,
        RenderType.CompositeState.builder()
            .setShadeModelState(smoothModel)
            .setLightmapState(disableLightmap)
            .texture(mipmapTexture)
            .createCompositeState(false)
    )

    @Suppress("INACCESSIBLE_TYPE")
    val solidFilteredOutline: RenderType = RenderType.of(
        "kami_solid_filtered_outline",
        DefaultVertexFormat.POSITION_COLOR_TEX,
        GL11.GL_QUADS,
        2097152 / 4,
        true,
        false,
        RenderType.CompositeState.builder()
            .setLightmapState(disableLightmap)
            .texture(mipmapTexture)
            .createCompositeState(false)
    )

    val layers = mapOf(
        solidFiltered to DefaultVertexFormat.BLOCK,
        solidFilteredOutline to DefaultVertexFormat.POSITION_COLOR_TEX
    )

    val filteredFramebuffer by lazy {
        RenderTarget(mc.window.width, mc.window.height, true, IS_SYSTEM_MAC)
    }
}