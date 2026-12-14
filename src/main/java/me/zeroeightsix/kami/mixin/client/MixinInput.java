package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.mixin.extend.ExtendedInput;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ClientInput.class)
public class MixinInput implements ExtendedInput {

    @Shadow
    public Input keyPresses;
    @Shadow
    protected Vec2 moveVector;

    @Override
    public ClientInput copy() {
        ClientInput copy = new ClientInput();
        ((ExtendedInput) copy).update(keyPresses, moveVector);
        return copy;
    }

    @Override
    public void update(ClientInput from) {
        MixinInput other = (MixinInput) (Object) from;
        this.update(other.keyPresses, other.moveVector);
    }

    @Override
    public void update(Input keyPresses, Vec2 moveVector) {
        this.keyPresses = keyPresses;
        this.moveVector = moveVector;
    }

    @Override
    public void setMoveVector(Vec2 moveVector) {
        this.moveVector = moveVector;
    }
}
