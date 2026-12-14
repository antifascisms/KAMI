package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ClipAtLedgeEvent;
import me.zeroeightsix.kami.event.PlayerAttackEntityEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class MixinPlayerEntity {

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    public void attack(Entity entity, CallbackInfo info) {
        PlayerAttackEntityEvent event = new PlayerAttackEntityEvent(entity);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            info.cancel();
        }
    }

    @ModifyReturnValue(method = "isStayingOnGroundSurface", at = @At("RETURN"))
    public boolean onClipAtLedge(boolean original) {
        ClipAtLedgeEvent event = new ClipAtLedgeEvent((Player) (Object) this, null);
        KamiMod.EVENT_BUS.post(event);
        if (event.getClip() != null) return event.getClip();
        return original;
    }

}
