package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.CanBeControlledEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Strider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets EntitySpeed steer mounts that would otherwise need a saddle / carrot on a stick / warped fungus on a stick.
 */
@Mixin({AbstractHorse.class, Pig.class, Strider.class})
public class MixinMountControl {

    @Inject(method = "getControllingPassenger", at = @At("RETURN"), cancellable = true)
    public void onGetControllingPassenger(CallbackInfoReturnable<LivingEntity> cir) {
        if (cir.getReturnValue() != null) return;
        Entity self = (Entity) (Object) this;
        if (!(self.getFirstPassenger() instanceof LocalPlayer player)) return;
        CanBeControlledEvent event = new CanBeControlledEvent(self, null);
        KamiMod.EVENT_BUS.post(event);
        if (!event.isCancelled() && Boolean.TRUE.equals(event.getCanBeSteered())) {
            cir.setReturnValue(player);
        }
    }

}
