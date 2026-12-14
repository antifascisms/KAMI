package me.zeroeightsix.kami.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Deque;
@Mixin(PoseStack.class)
public interface IMatrixStack {

    @Accessor
    Deque<PoseStack.Pose> getStack();

}
