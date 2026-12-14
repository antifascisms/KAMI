package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.Timer;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DeltaTracker.Timer.class)
public class MixinRenderTickCounter {

    @Shadow
    private float deltaTicks;

    @Shadow
    private float deltaTickResidual;

    @Inject(method = "advanceGameTime", at = @At(value = "FIELD", target = "Lnet/minecraft/client/DeltaTracker$Timer;lastMs:J", opcode = org.objectweb.asm.Opcodes.PUTFIELD))
    public void onBeginRenderTick(long timeMillis, CallbackInfoReturnable<Integer> cir) {
        float modifier = Timer.INSTANCE.getSpeedModifier();
        if (modifier != 1f) deltaTicks *= modifier;
    }

}
