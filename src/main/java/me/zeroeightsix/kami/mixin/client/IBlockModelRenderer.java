package me.zeroeightsix.kami.mixin.client;

import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.BitSet;
import java.util.List;
@Mixin(ModelBlockRenderer.class)
public interface IBlockModelRenderer {

    @Invoker
    void callRenderQuad(BlockAndTintGetter blockRenderView, BlockState blockState, BlockPos blockPos, VertexConsumer vertexConsumer, PoseStack.Pose entry, BakedQuad bakedQuad, float f, float g, float h, float i, int j, int k, int l, int m, int n);

}
