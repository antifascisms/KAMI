package me.zeroeightsix.kami.feature.module.player;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
@Module.Info(name = "PitchLock", category = Module.Category.PLAYER)
public class PitchLock extends Module {

    @Setting(name = "Auto")
    private boolean auto = true;
    @Setting(name = "Pitch")
    private float pitch = 180f;
    @Setting(name = "Slice")
    private int slice = 8;

    @EventHandler
    private Listener<TickEvent.InGame> updateListener = new Listener<>(event -> {
        LocalPlayer player = event.getPlayer();
        if (slice == 0) return;
        if (auto) {
            int angle = 360 / slice;
            float pitch = player.getXRot();
            pitch = Math.round(pitch / angle) * angle;
            player.setXRot(pitch);
            Entity vehicle = player.getVehicle();
            if (player.isPassenger() && vehicle != null) vehicle.setXRot(pitch);
        } else {
            player.setXRot(Mth.clamp(pitch - 180, -180, 180));
        }
    });

}
