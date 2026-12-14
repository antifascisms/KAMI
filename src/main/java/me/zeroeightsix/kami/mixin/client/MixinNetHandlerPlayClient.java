package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.ChunkEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
@Mixin(ClientPacketListener.class)
public class MixinNetHandlerPlayClient {

    @Inject(method = "onChunkData",
            at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/client/multiplayer/ClientChunkCache;loadChunkFromPacket(IILnet/minecraft/world/level/chunk/ChunkBiomeContainer;Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/nbt/CompoundTag;IZ)Lnet/minecraft/world/level/chunk/LevelChunk;"),
            locals = LocalCapture.CAPTURE_FAILHARD)
    private void read(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci, int i, int j, ChunkBiomeContainer biomeArray, LevelChunk worldChunk) {
        KamiMod.EVENT_BUS.post(new ChunkEvent.Load(worldChunk, packet));
    }

}
