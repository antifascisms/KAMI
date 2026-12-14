package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface ICamera {

    @Invoker("setPosition")
    void callSetPos(Vec3 pos);

    @Invoker("setRotation")
    void callSetRotation(float yaw, float pitch);

}
