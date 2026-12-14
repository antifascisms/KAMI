package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.mixin.extend.ExtendedInput;
import net.minecraft.client.player.ClientInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(Input.class)
public class MixinInput implements ExtendedInput {

    @Shadow
    public float movementSideways;
    @Shadow
    public float movementForward;
    @Shadow
    public boolean pressingForward;
    @Shadow
    public boolean pressingBack;
    @Shadow
    public boolean pressingLeft;
    @Shadow
    public boolean pressingRight;
    @Shadow
    public boolean jumping;
    @Shadow
    public boolean sneaking;

    @Override
    public Input copy() {
        Input copy = new Input();
        ((ExtendedInput) copy).update(movementSideways, movementForward, pressingForward, pressingBack, pressingLeft, pressingRight, jumping, sneaking);
        return copy;
    }

    @Override
    public void update(Input from) {
        this.update(from.leftImpulse, from.forwardImpulse, from.up, from.down, from.left, from.right, from.jumping, from.shiftKeyDown);
    }

    @Override
    public void update(float movementSideways, float movementForward, boolean pressingForward, boolean pressingBack, boolean pressingLeft, boolean pressingRight, boolean jumping, boolean sneaking) {
        this.forwardImpulse = movementForward;
        this.leftImpulse = movementSideways;
        this.up = pressingForward;
        this.down = pressingBack;
        this.left = pressingLeft;
        this.right = pressingRight;
        this.jumping = jumping;
        this.shiftKeyDown = sneaking;
    }
}
