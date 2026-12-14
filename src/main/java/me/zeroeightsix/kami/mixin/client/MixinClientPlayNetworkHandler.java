package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.SignSpammer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
@Mixin(ClientPacketListener.class)
public abstract class MixinClientPlayNetworkHandler {
    @Shadow
    public abstract void sendPacket(Packet<?> packet);

    @Inject(
            method = "onSignEditorOpen",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;openEditSignScreen(Lnet/minecraft/world/level/block/entity/SignBlockEntity;)V"
            ),
            cancellable = true,
            locals = LocalCapture.CAPTURE_FAILSOFT
    )
    private void onSignEditorOpen(ClientboundOpenSignEditorPacket packet, CallbackInfo ci, BlockEntity blockEntity) {
        // this variable is just here for some deduplication
        SignSpammer spammer = SignSpammer.INSTANCE;
        if (spammer.getEnabled()) {
            this.sendPacket(
                    new ServerboundSignUpdatePacket(
                            packet.getPos(),
                            spammer.getLine1(),
                            spammer.getLine2(),
                            spammer.getLine3(),
                            spammer.getLine4()
                    )
            );
            blockEntity.markDirty();
            // cancel to not open edit screen
            ci.cancel();
        }
    }
}
