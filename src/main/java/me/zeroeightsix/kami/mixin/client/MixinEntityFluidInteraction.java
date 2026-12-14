package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.MoveEntityFluidEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityFluidInteraction.class)
public class MixinEntityFluidInteraction {

    @ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;getFlow(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 kami$getFlow(Vec3 flow, @Local(argsOnly = true) Entity entity) {
        MoveEntityFluidEvent event = new MoveEntityFluidEvent(entity, flow);
        KamiMod.EVENT_BUS.post(event);
        return event.isCancelled() ? Vec3.ZERO : event.getMovement();
    }

}
