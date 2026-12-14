package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.CameraUpdateEvent;
import me.zeroeightsix.kami.feature.module.ModuleCamera;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class MixinCamera {

    @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
    private void kami$getMaxZoom(float cameraDist, CallbackInfoReturnable<Float> cir) {
        if (ModuleCamera.INSTANCE.getEnabled() && ModuleCamera.INSTANCE.getClip()) {
            cir.setReturnValue((float) ModuleCamera.INSTANCE.getDesiredDistance());
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "getMaxZoom", at = @At("HEAD"), argsOnly = true)
    private float kami$desiredDistance(float cameraDist) {
        if (ModuleCamera.INSTANCE.getEnabled()) return (float) ModuleCamera.INSTANCE.getDesiredDistance();
        return cameraDist;
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    public void onUpdate(float partialTicks, CallbackInfo ci) {
        CameraUpdateEvent event = new CameraUpdateEvent((Camera) (Object) this, partialTicks);
        KamiMod.EVENT_BUS.post(event);
    }

}
