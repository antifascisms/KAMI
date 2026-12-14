package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.RenderWeatherEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public class MixinWeatherEffectRenderer {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    public void onRenderWeather(ClientLevel level, float partialTicks, Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci) {
        RenderWeatherEvent event = new RenderWeatherEvent();
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            renderState.intensity = 0f;
            renderState.rainColumns.clear();
            renderState.snowColumns.clear();
        }
    }

}
