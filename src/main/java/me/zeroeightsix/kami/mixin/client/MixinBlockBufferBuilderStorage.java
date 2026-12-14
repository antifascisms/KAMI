package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.world.KamiRenderLayers;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ChunkBufferBuilderPack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.stream.Collectors;
@Mixin(ChunkBufferBuilderPack.class)
public class MixinBlockBufferBuilderStorage {

    @Shadow @Final private Map<RenderType, BufferBuilder> builders;

    @Inject(method = "<init>", at = @At("TAIL"))
    public void onInit(CallbackInfo ci) {
        this.builders.putAll(KamiRenderLayers.INSTANCE.getLayers().entrySet().betweenClosedStream().collect(Collectors.toMap(Map.Entry::getKey, entry -> new BufferBuilder(entry.getKey().bufferSize()))));
    }

}
