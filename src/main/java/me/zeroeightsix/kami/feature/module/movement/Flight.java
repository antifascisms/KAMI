package me.zeroeightsix.kami.feature.module.movement;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.hidden.PlayerMovementSpoofer;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.util.EntityUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.Vec2;
import me.zeroeightsix.kami.mixin.client.IEntity;
import net.minecraft.world.level.GameType;
@Module.Info(category = Module.Category.MOVEMENT, description = "Makes the player fly", name = "Flight")
public class Flight extends Module {

    @Setting(name = "Speed")
    private @Setting.Constrain.Range(min = 0, max = 10, step = 0.5) float speed = 1f;
    @Setting(name = "Mode")
    private FlightMode mode = FlightMode.VANILLA;

    private transient FlightCapabilities capabilities;

    @EventHandler
    private Listener<TickEvent.InGame> updateListener = new Listener<>(event -> {
        LocalPlayer player = event.getPlayer();
        switch (mode) {
            case STATIC:
                player.getAbilities().flying = false;
                Vec2 input = player.input.getMoveVector();
                player.setDeltaMovement(IEntity.movementInputToVelocity(new Vec3(input.x, 0, input.y), speed, player.getYRot()));

                if (mc.options.keyJump.isDown()) {
                    player.push(0, speed, 0);
                }
                if (mc.options.keyShift.isDown()) {
                    player.push(0, -speed, 0);
                }
                break;
            case VANILLA:
                player.getAbilities().setFlyingSpeed(speed / 20f);
                player.getAbilities().flying = true;
                if (player.getAbilities().instabuild) return;
                player.getAbilities().mayfly = true;
                break;
            case PACKET:
                if (player.isDeadOrDying()) return;

                int angle;

                boolean forward = mc.options.keyUp.isDown();
                boolean left = mc.options.keyLeft.isDown();
                boolean right = mc.options.keyRight.isDown();
                boolean back = mc.options.keyDown.isDown();

                if (left && right) angle = forward ? 0 : back ? 180 : -1;
                else if (forward && back) angle = left ? -90 : (right ? 90 : -1);
                else {
                    angle = left ? -90 : (right ? 90 : 0);
                    if (forward) angle /= 2;
                    else if (back) angle = 180 - (angle / 2);
                }

                if (angle != -1 && (forward || left || right || back)) {
                    float yaw = player.getYRot() + angle;
                    player.setDeltaMovement(EntityUtil.getRelativeX(yaw) * 0.2f, player.getDeltaMovement().y, EntityUtil.getRelativeZ(yaw) * 0.2f);
                }

                EntityUtil.updateVelocityY(player, 0);

                PlayerMovementSpoofer.INSTANCE.setPosition(new Vec3(player.getX() + player.getDeltaMovement().x, player.getY() + (Minecraft.getInstance().options.keyJump.isDown() ? 0.0622 : 0) - (Minecraft.getInstance().options.keyShift.isDown() ? 0.0622 : 0), player.getZ() + player.getDeltaMovement().z),
                        PlayerMovementSpoofer.Priority.NORMAL,
                        PlayerMovementSpoofer.Mode.INSTANT);
                PlayerMovementSpoofer.INSTANCE.setPosition(new Vec3(player.getX() + player.getDeltaMovement().x, player.getY() - 42069 /* nice */, player.getZ() + player.getDeltaMovement().z),
                        PlayerMovementSpoofer.Priority.NORMAL,
                        PlayerMovementSpoofer.Mode.INSTANT);
                break;
        }
    });

    @Override
    public void onEnable() {
        this.capabilities = mc.player != null ?
                new FlightCapabilities(mc.player.getAbilities().flying, mc.player.getAbilities().getFlyingSpeed(), mc.player.getAbilities().mayfly) :
                FlightCapabilities.SURVIVAL;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null)
            capabilities.apply();
    }

    public enum FlightMode {
        VANILLA, STATIC, PACKET
    }

    private static class FlightCapabilities {
        final boolean flying;
        final float flightSpeed;
        final boolean allowFlying;

        static FlightCapabilities SURVIVAL = new FlightCapabilities(false, 0.05f, false);

        private FlightCapabilities(boolean flying, float flightSpeed, boolean allowFlying) {
            this.flying = flying;
            this.flightSpeed = flightSpeed;
            this.allowFlying = allowFlying;
        }

        public void apply() {
            assert mc.player != null;

            mc.player.getAbilities().flying = this.flying;
            mc.player.getAbilities().setFlyingSpeed(this.flightSpeed);
            mc.player.getAbilities().mayfly = this.allowFlying;
        }
    }

}
