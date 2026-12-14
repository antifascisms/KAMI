package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.Colour;
import me.zeroeightsix.kami.feature.module.ESP;
import me.zeroeightsix.kami.mixin.duck.HotSwappable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class MixinBlockEntityRenderDispatcher {
    @Redirect(method = "net/minecraft/client/render/block/entity/BlockEntityRenderDispatcher.method_23081(Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;render(Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V")
    )
    private static <E extends BlockEntity> void onRender(BlockEntityRenderer<E> renderer, E blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers) {
        if (ESP.instance.getEnabled()) {
            Colour colour = ESP.instance.getBlockEntityTargets().get(blockEntity);
            if (colour != null) {
                ((HotSwappable) Minecraft.getInstance().levelRenderer).swapWhile(() -> {
                    OutlineBufferSource provider = ESP.instance.getEntityOutlineVertexConsumerProvider();
                    provider.setColor((int) (colour.getR() * 255), (int) (colour.getG() * 255), (int) (colour.getB() * 255), (int) (colour.getA() * 255));
                    render(renderer, blockEntity, tickDelta, matrices, provider);
                });
                return;
            }
        }
        render(renderer, blockEntity, tickDelta, matrices, vertexConsumers);
    }

    @Shadow
    private static <T extends BlockEntity> void render(BlockEntityRenderer<T> renderer, T blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers) {
    }
}
