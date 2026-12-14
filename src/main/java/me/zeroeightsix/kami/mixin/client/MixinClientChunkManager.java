package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ChunkEvent;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientChunkCache.class)
public abstract class MixinClientChunkManager {

    @Shadow
    public abstract LevelChunk getChunk(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus targetStatus, boolean loadOrGenerate);

    @Inject(method = "drop", at = @At("HEAD"))
    public void onUnload(ChunkPos pos, CallbackInfo ci) {
        LevelChunk chunk = getChunk(pos.x(), pos.z(), net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false);
        if (chunk != null) KamiMod.EVENT_BUS.post(new ChunkEvent.Unload(chunk));
    }

    @Inject(method = "replaceWithPacketData", at = @At("RETURN"))
    public void onLoad(int chunkX, int chunkZ, ClientboundLevelChunkPacketData chunkData, CallbackInfoReturnable<LevelChunk> cir) {
        if (cir.getReturnValue() != null) KamiMod.EVENT_BUS.post(new ChunkEvent.Load(cir.getReturnValue()));
    }

}
