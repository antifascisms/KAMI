package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.EntityEvent;
import me.zeroeightsix.kami.event.EntityVelocityMultiplierEvent;
import me.zeroeightsix.kami.event.MoveEntityFluidEvent;
import me.zeroeightsix.kami.event.UpdateLookEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Entity.class)
public abstract class MixinEntity  {

    @Shadow public Level world;

    @Redirect(method = "pushAwayFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addVelocity(DDD)V", ordinal = 0))
    public void addVelocity(Entity entity, double x, double y, double z) {
        EntityEvent.EntityCollision event = new EntityEvent.EntityCollision(entity, x, y, z);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) return;
        entity.addVelocity(event.getX(), event.getY(), event.getZ());
    }

    @Redirect(method = "updateMovementInFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;getVelocity(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;"))
    public Vec3 getVelocity(FluidState fluidState, BlockGetter world, BlockPos pos) {
        Vec3 vec = fluidState.getVelocity(world, pos);
        MoveEntityFluidEvent event = new MoveEntityFluidEvent(((Entity) (Object) this), vec);
        KamiMod.EVENT_BUS.post(event);
        return event.isCancelled() ? Vec3.ZERO : event.getMovement();
    }

    @Inject(method = "getVelocityMultiplier", at = @At("RETURN"), cancellable = true)
    public void onGetVelocityMultiplier(CallbackInfoReturnable<Float> cir) {
        float returnValue = cir.getReturnValue();
        EntityVelocityMultiplierEvent event = new EntityVelocityMultiplierEvent((Entity) (Object) this, returnValue);
        KamiMod.EVENT_BUS.post(event);
        if (!event.isCancelled() && event.getMultiplier() != returnValue) {
            cir.setReturnValue(event.getMultiplier());
        }
    }

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    public void onChangeLookDirection(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        UpdateLookEvent event = new UpdateLookEvent(cursorDeltaX, cursorDeltaY);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) ci.cancel();
    }

}
