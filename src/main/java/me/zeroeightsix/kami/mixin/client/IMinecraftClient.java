package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface IMinecraftClient {

    @Accessor("rightClickDelay")
    void setItemUseCooldown(int itemUseCooldown);

    @Accessor("rightClickDelay")
    int getItemUseCooldown();

    @Invoker("startAttack")
    boolean callDoAttack();

    @Invoker("startUseItem")
    void callDoItemUse();

    @Accessor("fps")
    static int getCurrentFps() {
        throw new UnsupportedOperationException("Untransformed mixin!");
    }

}
