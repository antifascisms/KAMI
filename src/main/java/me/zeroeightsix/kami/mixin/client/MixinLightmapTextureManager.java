package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.Brightness;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class MixinLightmapTextureManager {

    @Inject(method = "extract", at = @At("TAIL"))
    public void kami$brightness(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        if (Brightness.shouldBeActive()) {
            renderState.nightVisionEffectIntensity = Math.max(renderState.nightVisionEffectIntensity, Brightness.getCurrentBrightness());
        }
    }
}
