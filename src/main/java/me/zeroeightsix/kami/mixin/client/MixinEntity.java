package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.EntityEvent;
import me.zeroeightsix.kami.event.EntityVelocityMultiplierEvent;
import me.zeroeightsix.kami.event.UpdateLookEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity {

    @WrapOperation(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V", ordinal = 0))
    public void kami$push(Entity entity, double x, double y, double z, Operation<Void> original) {
        EntityEvent.EntityCollision event = new EntityEvent.EntityCollision(entity, x, y, z);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) return;
        original.call(entity, event.getX(), event.getY(), event.getZ());
    }

    @ModifyReturnValue(method = "getBlockSpeedFactor", at = @At("RETURN"))
    public float kami$getBlockSpeedFactor(float returnValue) {
        EntityVelocityMultiplierEvent event = new EntityVelocityMultiplierEvent((Entity) (Object) this, returnValue);
        KamiMod.EVENT_BUS.post(event);
        if (!event.isCancelled()) return event.getMultiplier();
        return returnValue;
    }

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    public void onChangeLookDirection(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        UpdateLookEvent event = new UpdateLookEvent(cursorDeltaX, cursorDeltaY);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) ci.cancel();
    }

}
