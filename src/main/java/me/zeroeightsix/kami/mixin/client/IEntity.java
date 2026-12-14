package me.zeroeightsix.kami.mixin.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(Entity.class)
public interface IEntity {

    @Invoker("movementInputToVelocity")
    static Vec3 movementInputToVelocity(Vec3 movementInput, float speed, float yaw) {
        throw new UnsupportedOperationException("Untransformed mixin!");
    }

}
