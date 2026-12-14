package me.zeroeightsix.kami.mixin.client;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerboundMovePlayerPacket.class)
public interface IPlayerMoveC2SPacket {

    @Mutable @Accessor("onGround")
    void setOnGround(boolean onGround);

    @Accessor("x")
    double getX();

    @Accessor("y")
    double getY();

    @Accessor("z")
    double getZ();

    @Mutable @Accessor("x")
    void setX(double x);

    @Mutable @Accessor("y")
    void setY(double y);

    @Mutable @Accessor("z")
    void setZ(double z);

    @Mutable @Accessor("yRot")
    void setYaw(float yaw);

    @Mutable @Accessor("xRot")
    void setPitch(float pitch);

    @Mutable @Accessor("hasPos")
    void setChangePosition(boolean changePosition);

    @Mutable @Accessor("hasRot")
    void setChangeLook(boolean changeLook);

}
