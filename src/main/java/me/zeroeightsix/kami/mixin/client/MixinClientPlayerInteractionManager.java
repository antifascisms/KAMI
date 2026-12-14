package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.PlayerAttackBlockEvent;
import me.zeroeightsix.kami.feature.hidden.TickSpeedMeter;
import me.zeroeightsix.kami.feature.module.player.TpsSync;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MixinClientPlayerInteractionManager {

    @Inject(method = "startDestroyBlock", at = @At("HEAD"))
    public void attackBlock(BlockPos position, Direction facing, CallbackInfoReturnable<Boolean> info) {
        PlayerAttackBlockEvent event = new PlayerAttackBlockEvent(position, facing);
        KamiMod.EVENT_BUS.post(event);
    }

    @ModifyExpressionValue(method = "continueDestroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroyProgress(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    public float calcBlockBreakingDelta(float original) {
        return original * (TpsSync.isSync() ? (TickSpeedMeter.INSTANCE.getTickRate() / 20f) : 1);
    }

}
