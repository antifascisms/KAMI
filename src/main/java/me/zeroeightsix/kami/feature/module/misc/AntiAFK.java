package me.zeroeightsix.kami.feature.module.misc;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;

import java.util.Objects;
import java.util.Random;
@Module.Info(name = "AntiAFK", category = Module.Category.MISC, description = "Moves in order not to get kicked. (May be invisible client-sided)")
public class AntiAFK extends Module {

    @Setting(name = "Swing")
    private boolean swing = true;
    @Setting(name = "Turn")
    private boolean turn = true;

    private Random random = new Random();

    @EventHandler
    private Listener<TickEvent.InGame> updateListener = new Listener<>(event -> {
        assert mc.gameMode != null;
        if (mc.gameMode.isDestroying()) return;

        LocalPlayer player = event.getPlayer();

        if (player.tickCount % 40 == 0 && swing)
            Objects.requireNonNull(mc.getConnection()).getConnection().send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, player.getYRot(), player.getXRot()));
        if (player.tickCount % 15 == 0 && turn)
            player.setYRot(random.nextFloat() * 360f - 180f);

        if (!(swing || turn) && player.tickCount % 80 == 0) {
            player.jumpFromGround();
        }
    });

}
