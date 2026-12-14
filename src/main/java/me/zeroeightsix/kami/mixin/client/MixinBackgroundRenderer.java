package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ApplyFogEvent;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class MixinBackgroundRenderer {

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void onApplyFog(CallbackInfoReturnable<FogData> cir) {
        ApplyFogEvent event = new ApplyFogEvent();
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            FogData fog = cir.getReturnValue();
            fog.environmentalStart = Float.MAX_VALUE / 2;
            fog.environmentalEnd = Float.MAX_VALUE;
            fog.renderDistanceStart = Float.MAX_VALUE / 2;
            fog.renderDistanceEnd = Float.MAX_VALUE;
        }
    }

}
