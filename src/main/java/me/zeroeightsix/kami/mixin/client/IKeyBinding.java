package me.zeroeightsix.kami.mixin.client;

import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(KeyMapping.class)
public interface IKeyBinding {

    @Accessor
    InputConstants.Key getBoundKey();
    @Accessor
    void setPressed(boolean pressed);

}
