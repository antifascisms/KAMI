package me.zeroeightsix.kami.feature.module.movement;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.util.EntityUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.util.Mth;

import java.util.Optional;
@Module.Info(name = "ElytraFlight", description = "Allows infinite elytra flying", category = Module.Category.MOVEMENT)
public class ElytraFlight extends Module {

    @Setting(name = "Mode")
    private ElytraFlightMode mode = ElytraFlightMode.BOOST;

    @EventHandler
    private Listener<TickEvent.InGame> updateListener = new Listener<>(event -> {
        LocalPlayer player = event.getPlayer();
        if (!player.isFallFlying()) return;
        switch (mode) {
            case BOOST:
                if (player.isUnderWater()) {
                    Optional.ofNullable(mc.getConnection()).ifPresent(handler -> handler.sendPacket(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING)));
                    return;
                }

                if (mc.options.keyJump.isDown()) {
                    EntityUtil.updateVelocityY(player, player.getVelocity().y + 0.08);
                } else if (mc.options.keyShift.isDown()) {
                    EntityUtil.updateVelocityY(player, player.getVelocity().y - 0.04);
                }

                if (mc.options.keyUp.isDown()) {
                    float yaw = (float) Math.toRadians(player.yaw);
                    player.addVelocity(Mth.sin(yaw) * -0.05F, 0, Mth.cos(yaw) * 0.05F);
                } else if (mc.options.keyDown.isDown()) {
                    float yaw = (float) Math.toRadians(player.yaw);
                    player.addVelocity(Mth.sin(yaw) * 0.05F, 0, Mth.cos(yaw) * -0.05F);
                }
                break;
            case FLY:
                player.abilities.flying = true;
        }
    });

    @Override
    public void onDisable() {
        assert mc.player != null;
        if (mc.player.abilities.creativeMode) return;
        mc.player.abilities.flying = false;
    }

    private enum ElytraFlightMode {
        BOOST, FLY,
    }

}
