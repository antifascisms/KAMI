package me.zeroeightsix.kami.mixin.client;

import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ClientboundPlayerPositionPacket.class)
public interface IPlayerPositionLookS2CPacket {

    @Accessor
    float getYaw();
    @Accessor
    float getPitch();

    @Accessor
    void setYaw(float yaw);
    @Accessor
    void setPitch(float pitch);

}
