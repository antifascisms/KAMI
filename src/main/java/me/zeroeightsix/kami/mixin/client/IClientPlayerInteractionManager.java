package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiPlayerGameMode.class)
public interface IClientPlayerInteractionManager {

    @Invoker("ensureHasSentCarriedItem")
    void invokeSyncSelectedSlot();

    @Accessor("destroyDelay")
    void setBlockBreakingCooldown(int blockBreakingCooldown);

}
