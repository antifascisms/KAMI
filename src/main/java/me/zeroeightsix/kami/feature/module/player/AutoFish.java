package me.zeroeightsix.kami.feature.module.player;

import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.PacketEvent;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.mixin.client.IMinecraftClient;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
@Module.Info(name = "AutoFish", category = Module.Category.MISC, description = "Automatically catch fish")
public class AutoFish extends Module {

    @EventHandler
    private Listener<PacketEvent.Receive> receiveListener = new Listener<>(event -> {
        if (mc.player != null && (mc.player.getMainHandStack().getItem() == Items.FISHING_ROD || mc.player.getOffhandItem().getItem() == Items.FISHING_ROD) && event.getPacket() instanceof ClientboundSoundPacket && SoundEvents.FISHING_BOBBER_SPLASH.equals(((ClientboundSoundPacket) event.getPacket()).getSound())) {
            new Thread(() -> {
                try {
                    Thread.startSleeping(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                ((IMinecraftClient) mc).callDoItemUse();
                try {
                    Thread.startSleeping(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                ((IMinecraftClient) mc).callDoItemUse();
            }).start();
        }
    });

}
