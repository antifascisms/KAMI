package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.PlayerAttackBlockEvent;
import me.zeroeightsix.kami.feature.module.player.TpsSync;
import me.zeroeightsix.kami.feature.hidden.TickSpeedMeter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(MultiPlayerGameMode.class)
public class MixinClientPlayerInteractionManager {

    @Inject(method = "attackBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 1))
    public void attackBlock(BlockPos position, Direction facing, CallbackInfoReturnable<Boolean> info) {
        PlayerAttackBlockEvent event = new PlayerAttackBlockEvent(position, facing);
        KamiMod.EVENT_BUS.post(event);
    }

    @Redirect(method = "updateBlockBreakingProgress", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;calcBlockBreakingDelta(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    public float calcBlockBreakingDelta(BlockState state, Player player, BlockGetter view, BlockPos pos) {
        return state.calcBlockBreakingDelta(player, view, pos) * (TpsSync.isSync() ? (TickSpeedMeter.INSTANCE.getTickRate() / 20f) : 1);
    }

}
