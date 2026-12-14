package me.zeroeightsix.kami.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface IKeyBinding {
    @Accessor("key")
    InputConstants.Key getBoundKey();

    @Accessor("isDown")
    void setPressed(boolean pressed);
}
