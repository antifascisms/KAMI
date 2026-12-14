package me.zeroeightsix.kami.mixin.extend;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public interface ExtendedInput {

    ClientInput copy();
    void update(ClientInput from);
    void update(Input keyPresses, Vec2 moveVector);
    void setMoveVector(Vec2 moveVector);

}
