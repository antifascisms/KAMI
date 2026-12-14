package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.SignSpammer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPlayNetworkHandler {

    @Inject(method = "handleOpenSignEditor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;openTextEdit(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/world/level/block/entity/SignTextSlot;)V"), cancellable = true)
    private void onSignEditorOpen(ClientboundOpenSignEditorPacket packet, CallbackInfo ci) {
        SignSpammer spammer = SignSpammer.INSTANCE;
        if (spammer.getEnabled()) {
            ((ClientPacketListener) (Object) this).send(new ServerboundSignUpdatePacket(
                    packet.pos(),
                    List.of(spammer.getLine1(), spammer.getLine2(), spammer.getLine3(), spammer.getLine4()),
                    packet.slot()
            ));
            // cancel to not open edit screen
            ci.cancel();
        }
    }
}
