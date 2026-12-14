package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.Freecam;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class MixinHandRenderer {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void kami$hideHands(CallbackInfo ci) {
        if (Freecam.INSTANCE.getEnabled()) ci.cancel();
    }
}
