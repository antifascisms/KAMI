package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;
@Mixin(ChunkRenderDispatcher.CompiledChunk.class)
public interface IChunkData {

    @Accessor
    Set<RenderType> getInitializedLayers();

    @Accessor
    void setEmpty(boolean empty);

    @Accessor
    Set<RenderType> getNonEmptyLayers();

}
