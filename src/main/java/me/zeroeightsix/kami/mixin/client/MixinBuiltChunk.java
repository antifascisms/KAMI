package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.world.KamiRenderLayers;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.stream.Collectors;
@Mixin(ChunkRenderDispatcher.RenderChunk.class)
public class MixinBuiltChunk {

    @Shadow @Final private Map<RenderType, VertexBuffer> buffers;

    @Inject(method = "<init>", at = @At("TAIL"))
    public void onInit(ChunkRenderDispatcher outer, CallbackInfo ci) {
        this.buffers.putAll(KamiRenderLayers.INSTANCE.getLayers().entrySet().betweenClosedStream().collect(Collectors.toMap(Map.Entry::getKey, entry -> new VertexBuffer(entry.getValue()))));
    }

}
