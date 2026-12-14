package me.zeroeightsix.kami.mixin.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(InputConstants.Type.class)
public interface IInputUtilType {

    @Accessor
    Int2ObjectMap<InputConstants.Key> getMap();

}
