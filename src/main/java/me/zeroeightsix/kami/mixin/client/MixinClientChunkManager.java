package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ChunkEvent;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
@Mixin(ClientChunkCache.class)
public class MixinClientChunkManager {

    @Inject(
            method = "unload",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientChunkCache;positionEquals(Lnet/minecraft/world/level/chunk/LevelChunk;II)Z"),
            locals = LocalCapture.CAPTURE_FAILHARD,
            cancellable = true
    )
    public void onUnload(int chunkX, int chunkZ, CallbackInfo ci, int i, LevelChunk worldChunk) {
        ChunkEvent.Unload unload = new ChunkEvent.Unload(worldChunk);
        KamiMod.EVENT_BUS.post(unload);
        if (unload.isCancelled()) ci.cancel();
    }

}
