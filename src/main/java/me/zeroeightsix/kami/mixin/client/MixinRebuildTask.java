package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.ESP;
import me.zeroeightsix.kami.util.OutlineVertexConsumer;
import me.zeroeightsix.kami.world.KamiRenderLayers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.ChunkBufferBuilderPack;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.lwjgl.opengl.GL11C.GL_QUADS;
@Mixin(targets = "net.minecraft.client.renderer.chunk.ChunkRenderDispatcher.RenderChunk.RebuildTask")
public class MixinRebuildTask {

    @Inject(method = "render(FFFLnet/minecraft/client/renderer/chunk/ChunkRenderDispatcher$CompiledChunk;Lnet/minecraft/client/renderer/ChunkBufferBuilderPack;)Ljava/util/Set;", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    public void onPop(float f, float g, float h, ChunkRenderDispatcher.CompiledChunk chunkData, ChunkBufferBuilderPack blockBufferBuilderStorage, CallbackInfoReturnable<Set<BlockEntity>> cir, int i, BlockPos blockPos, BlockPos blockPos2, VisGraph chunkOcclusionDataBuilder, Set set, RenderChunkRegion chunkRendererRegion, PoseStack matrixStack, Random random, BlockRenderDispatcher blockRenderManager, Iterator var15, BlockPos blockPos3, BlockState blockState, RenderLayer renderLayer2, BufferBuilder bufferBuilder2) {
        Block block = blockState.getBlock();
        IChunkData iChunkData = (IChunkData) chunkData;
        VertexConsumer consumer = null;

        RenderLayer solidLayer = null;
        RenderLayer outlineLayer = null;

        ESP.ESPTarget target = ESP.INSTANCE.getBlockTargets().get(block);
        
        if (target == null) return;

        if (target.getSolid()) {
            solidLayer = KamiRenderLayers.INSTANCE.getSolidFiltered();
            BufferBuilder builder = blockBufferBuilderStorage.get(solidLayer);
            if (iChunkData.getInitializedLayers().add(solidLayer)) {
                builder.begin(GL_QUADS, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
            }

            consumer = builder;
        }

        if (target.getOutline()) { // if: has outline
            outlineLayer = KamiRenderLayers.INSTANCE.getSolidFilteredOutline();
            BufferBuilder outlineBuilder = blockBufferBuilderStorage.get(outlineLayer);
            if (iChunkData.getInitializedLayers().add(outlineLayer)) {
                outlineBuilder.begin(GL_QUADS, VertexFormats.POSITION_COLOR_TEXTURE);
            }
            int[] outlineColour = target.getOutlineColour().asInts();
            OutlineVertexConsumer outlineVertexConsumer = new OutlineVertexConsumer(
                outlineBuilder,
                outlineColour[1],
                outlineColour[2],
                outlineColour[3],
                outlineColour[0]
            );

            if (consumer != null)
                consumer = VertexConsumers.dual(consumer, outlineVertexConsumer);
            else
                consumer = outlineVertexConsumer;
        }

        if (consumer == null) return;

        if (renderFlatUnlit(blockRenderManager, blockState, blockPos3, chunkRendererRegion, matrixStack, consumer, random)) {
            iChunkData.setEmpty(false);
            if (solidLayer != null)
                iChunkData.getNonEmptyLayers().add(solidLayer);
            if (outlineLayer != null)
                iChunkData.getNonEmptyLayers().add(outlineLayer);
        }
    }

    private static boolean renderFlatUnlit(BlockRenderDispatcher manager, BlockState blockState, BlockPos blockPos, BlockAndTintGetter blockRenderView, PoseStack matrixStack, VertexConsumer vertexConsumer, Random random) {
        RenderShape blockRenderType = blockState.getRenderShape();
        if (blockRenderType != RenderShape.MODEL) return false;

        boolean ret = false;

        Vec3 vec3d = blockState.getOffset(blockRenderView, blockPos);
        matrixStack.translate(vec3d.x, vec3d.y, vec3d.z);

        long seed = blockState.getSeed(blockPos);
        BakedModel bakedModel = manager.getModel(blockState);
        for (Direction direction : Direction.values()) {
            BlockPos side = blockPos.offset(direction);
            BlockState sideState = blockRenderView.getBlockState(side);
            if (ESP.INSTANCE.getBlockTargets().get(sideState.getBlock()) != null && !Block.shouldRenderFace(blockState, blockRenderView, blockPos, direction)) continue;

            random.setSeed(seed);

            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, random);
            if (!list.isEmpty()) {
                renderQuadsFlatUnlit(manager, blockRenderView, blockState, blockPos, 0xf000f0, OverlayTexture.DEFAULT_UV, matrixStack, vertexConsumer, list);
                ret = true;
            }
        }

        random.setSeed(seed);

        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            renderQuadsFlatUnlit(manager, blockRenderView, blockState, blockPos, -1, OverlayTexture.DEFAULT_UV, matrixStack, vertexConsumer, list2);
            ret = true;
        }

        return ret;
    }

    private static void renderQuadsFlatUnlit(BlockRenderDispatcher manager, BlockAndTintGetter blockRenderView, BlockState blockState, BlockPos blockPos, int i, int j, PoseStack matrixStack, VertexConsumer vertexConsumer, List<BakedQuad> list) {
        IBlockModelRenderer renderer = (IBlockModelRenderer) manager.getModelRenderer();
        PoseStack.Pose model = matrixStack.last();
        for (BakedQuad quad : list) {
            float quadBrightness = blockRenderView.getShade(quad.getDirection(), quad.isShade());
            renderer.callRenderQuad(blockRenderView, blockState, blockPos, vertexConsumer, model, quad, quadBrightness, quadBrightness, quadBrightness, quadBrightness, i, i, i, i, j);
        }
    }

}
