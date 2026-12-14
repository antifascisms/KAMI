package me.zeroeightsix.kami.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import me.zeroeightsix.kami.Colour;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.RenderWeatherEvent;
import me.zeroeightsix.kami.feature.module.ESP;
import me.zeroeightsix.kami.feature.module.Freecam;
import me.zeroeightsix.kami.mixin.duck.HotSwappable;
import me.zeroeightsix.kami.world.KamiRenderLayers;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.render.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer implements HotSwappable {

    @Shadow
    @Final
    private Minecraft client;

    @Shadow
    private RenderTarget entityOutlinesFramebuffer;

    @Shadow
    protected abstract void renderEntity(Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta, PoseStack matrices, VertexConsumerProvider vertexConsumers);

    @Shadow
    protected abstract void renderLayer(RenderLayer renderLayer, PoseStack matrixStack, double d, double e, double f);

    @Mutable
    @Shadow @Final private VertexFormat vertexFormat;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OutlineBufferSource;draw()V"))
    public void onDraw(PoseStack matrices, float tickDelta, long limitTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager, Matrix4f matrix4f, CallbackInfo ci) {
        // Render the vertices in the buffer
        swapWhile(() -> ESP.INSTANCE.getEntityOutlineVertexConsumerProvider().draw());

        // Apply the outline shader to our freshly drawn-to framebuffer
        ESP.INSTANCE.getOutlineShader().runTick(tickDelta);
        this.minecraft.getMainRenderTarget().bindWrite(false);
    }

    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    public void onRenderWeather(LightmapTextureManager manager, float f, double d, double e, double g, CallbackInfo ci) {
        RenderWeatherEvent event = new RenderWeatherEvent(manager, f, d, e, g);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isThirdPerson()Z"))
    public boolean isThirdPerson(Camera camera) {
        if (Freecam.INSTANCE.getEnabled()) return true;
        return camera.isThirdPerson();
    }

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;setupTerrain(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;ZIZ)V"), index = 4)
    public boolean isSpectator(boolean isSpectator) {
        return Freecam.INSTANCE.getEnabled() || isSpectator;
    }

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    public void renderEntity(WorldRenderer worldRenderer, Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta, PoseStack matrices, VertexConsumerProvider vertexConsumers) {
        if (ESP.INSTANCE.getEnabled()) {
            Colour colour = ESP.INSTANCE.getEntityTargets().get(entity);
            if (colour != null) {
                swapWhile(() -> {
                    OutlineVertexConsumerProvider provider = ESP.INSTANCE.getEntityOutlineVertexConsumerProvider();
                    provider.setColor((int) (colour.getR() * 255), (int) (colour.getG() * 255), (int) (colour.getB() * 255), (int) (colour.getA() * 255));
                    this.renderEntity(entity, cameraX, cameraY, cameraZ, tickDelta, matrices, provider);
                });
                return;
            }
        }
        this.renderEntity(entity, cameraX, cameraY, cameraZ, tickDelta, matrices, vertexConsumers);
    }

    @Inject(method = "onResized", at = @At("TAIL"))
    public void onResized(int i, int j, CallbackInfo ci) {
        KamiRenderLayers.INSTANCE.getFilteredFramebuffer().resize(i, j, false);
    }

    @Inject(method = "render", at = @At("HEAD"))
    public void onRender(PoseStack matrices, float tickDelta, long limitTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager, Matrix4f matrix4f, CallbackInfo ci) {
        ESP.INSTANCE.getOutlineFramebuffer().clear(Minecraft.ON_OSX);
        KamiRenderLayers.INSTANCE.getFilteredFramebuffer().clear(Minecraft.ON_OSX);
        this.minecraft.getMainRenderTarget().bindWrite(false);
    }

    @Inject(method = "drawEntityOutlinesFramebuffer", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;draw(IIZ)V"))
    public void onDrawEntityOutlinesFramebuffer(CallbackInfo ci) {
        KamiRenderLayers.INSTANCE.getFilteredFramebuffer().draw(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight(), false);
        ESP.INSTANCE.getOutlineFramebuffer().draw(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight(), false);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OutlineBufferSource;draw()V", shift = At.Shift.BEFORE), locals = LocalCapture.CAPTURE_FAILHARD)
    public void onDrawOutlineVertexConsumers(PoseStack matrixStack, float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager, Matrix4f matrix4f, CallbackInfo ci, ProfilerFiller profiler, Vec3 vec3d, double d, double e, double g, Matrix4f matrix4f2, boolean bl2, Frustum frustum2, boolean bl4, VertexConsumerProvider.Immediate immediate) {
        immediate.draw(KamiRenderLayers.INSTANCE.getSolidFilteredOutline());
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLayer(Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/PoseStack;DDD)V", ordinal = 0, shift = At.Shift.AFTER))
    public void afterRenderSolidLayer(PoseStack matrixStack, float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager, Matrix4f matrix4f, CallbackInfo ci) {
        if (!ESP.INSTANCE.getEnabled()) return;
        Vec3 pos = camera.getPos();
        double x = pos.x;
        double y = pos.y;
        double z = pos.z;
        RenderTarget framebuffer = KamiRenderLayers.INSTANCE.getFilteredFramebuffer();
        framebuffer.bindWrite(false);
        renderLayer(KamiRenderLayers.INSTANCE.getSolidFiltered(), matrixStack, x, y, z);

        framebuffer = ESP.INSTANCE.getOutlineFramebuffer().getMainRenderTarget();
        framebuffer.bindWrite(false);
        VertexFormat oldVertexFormat = this.vertexFormat;
        this.vertexFormat = VertexFormats.POSITION_COLOR_TEXTURE;
        RenderSystem.setupOutline();
        renderLayer(KamiRenderLayers.INSTANCE.getSolidFilteredOutline(), matrixStack, x, y, z);
        RenderSystem.teardownOutline();
        this.vertexFormat = oldVertexFormat;

        Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
    }

    @Override
    public void swapWhile(Runnable runnable) {
        RenderTarget entityOutlinesFramebuffer = this.entityOutlinesFramebuffer;
        this.entityOutlinesFramebuffer = ESP.INSTANCE.getOutlineFramebuffer().getMainRenderTarget();
        runnable.run();
        this.entityOutlinesFramebuffer = entityOutlinesFramebuffer;
    }

}
