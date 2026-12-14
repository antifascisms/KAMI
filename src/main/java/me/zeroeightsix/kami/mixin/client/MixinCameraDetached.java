package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.Freecam;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class MixinCameraDetached {

    /** Makes the player's own body render while in freecam. */
    @Inject(method = "isDetached", at = @At("HEAD"), cancellable = true)
    public void kami$isDetached(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.INSTANCE.getEnabled()) cir.setReturnValue(true);
    }

}
