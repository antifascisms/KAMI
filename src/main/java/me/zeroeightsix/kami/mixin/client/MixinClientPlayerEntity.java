package me.zeroeightsix.kami.mixin.client;

import com.mojang.authlib.GameProfile;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.CloseScreenInPortalEvent;
import me.zeroeightsix.kami.event.EntityEvent;
import me.zeroeightsix.kami.event.PlayerMoveEvent;
import me.zeroeightsix.kami.feature.module.NoSlowDown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LocalPlayer.class)
public abstract class MixinClientPlayerEntity extends AbstractClientPlayer {

    @Shadow
    public Input input;

    public MixinClientPlayerEntity(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method = "updateHealth", at = @At("HEAD"))
    public void onUpdateHealth(float health, CallbackInfo ci) {
        EntityEvent.UpdateHealth event = new EntityEvent.UpdateHealth((LocalPlayer) (Object) this, health);
        KamiMod.EVENT_BUS.post(event);
    }

    @Inject(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(Z)V", shift = At.Shift.AFTER))
    public void onTickMovement(CallbackInfo ci) {
        // Cancel item use slowdown
        if (NoSlowDown.INSTANCE.getEnabled() && this.isUsingItem() && !this.isPassenger()) {
            Input var10000 = this.input;
            var10000.forwardImpulse /= 0.2F;
            var10000.leftImpulse /= 0.2F;
        }
    }

    @Redirect(method = "updateNausea", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isPauseScreen()Z", ordinal = 0), allow = 1, require = 1)
    public boolean isPauseScreen(Screen screen) {
        CloseScreenInPortalEvent event = new CloseScreenInPortalEvent(screen);
        KamiMod.EVENT_BUS.post(event);
        return event.isCancelled() || screen.isPauseScreen();
    }

    @Shadow
    public abstract boolean isUsingItem();

    @Inject(method = "move", cancellable = true, at = @At("HEAD"))
    public void move(MoverType type, Vec3 vec, CallbackInfo info) {
        PlayerMoveEvent event = new PlayerMoveEvent(type, vec);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) info.cancel();
    }

}
