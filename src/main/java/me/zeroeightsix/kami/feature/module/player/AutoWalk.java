package me.zeroeightsix.kami.feature.module.player;

import net.minecraft.world.phys.Vec2;
import me.zeroeightsix.kami.mixin.extend.ExtendedInput;
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.module.Module;
@Module.Info(name = "AutoWalk", category = Module.Category.PLAYER)
public class AutoWalk extends Module {

    @Setting(name = "Mode")
    private AutoWalkMode mode = AutoWalkMode.FORWARD;

    @EventHandler
    private Listener<TickEvent.InGame> tickListener = new Listener<>(event -> {
        assert mc.player != null;
        ((ExtendedInput) mc.player.input).setMoveVector(new Vec2(mc.player.input.getMoveVector().x, mode.forward));
    });

    private enum AutoWalkMode {
        FORWARD(1), BACKWARDS(-1);
        final int forward;

        AutoWalkMode(int forward) {
            this.forward = forward;
        }
    }

}
