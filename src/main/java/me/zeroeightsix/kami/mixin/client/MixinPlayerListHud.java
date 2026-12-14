package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.ExtraTab;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class MixinPlayerListHud {

    @ModifyConstant(method = "getPlayerInfos", constant = @Constant(longValue = 80L))
    public long tabLimit(long limit) {
        return ExtraTab.INSTANCE.getEnabled() ? ExtraTab.tabSize : limit;
    }

    @Inject(method = "getNameForDisplay", at = @At("HEAD"), cancellable = true)
    public void getPlayerName(PlayerInfo networkPlayerInfoIn, CallbackInfoReturnable<Component> returnable) {
        if (ExtraTab.INSTANCE.getEnabled()) {
            returnable.setReturnValue(ExtraTab.getPlayerName(networkPlayerInfoIn));
        }
    }

}
