package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.CloseScreenInPortalEvent;
import me.zeroeightsix.kami.event.EntityEvent;
import me.zeroeightsix.kami.event.PlayerMoveEvent;
import me.zeroeightsix.kami.feature.module.NoSlowDown;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class MixinClientPlayerEntity {

    @Inject(method = "hurtTo", at = @At("HEAD"))
    public void onUpdateHealth(float health, CallbackInfo ci) {
        EntityEvent.UpdateHealth event = new EntityEvent.UpdateHealth((LocalPlayer) (Object) this, health);
        KamiMod.EVENT_BUS.post(event);
    }

    // Cancel item use slowdown
    @ModifyReturnValue(method = "itemUseSpeedMultiplier", at = @At("RETURN"))
    private float kami$noSlowDown(float original) {
        if (NoSlowDown.INSTANCE.getEnabled()) return 1f;
        return original;
    }

    @ModifyExpressionValue(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isAllowedInPortal()Z"))
    public boolean kami$isAllowedInPortal(boolean original) {
        Screen screen = net.minecraft.client.Minecraft.getInstance().gui.screen();
        CloseScreenInPortalEvent event = new CloseScreenInPortalEvent(screen);
        KamiMod.EVENT_BUS.post(event);
        return event.isCancelled() || original;
    }

    @Inject(method = "move", cancellable = true, at = @At("HEAD"))
    public void move(MoverType type, Vec3 vec, CallbackInfo info) {
        PlayerMoveEvent event = new PlayerMoveEvent(type, vec);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) info.cancel();
    }

}
