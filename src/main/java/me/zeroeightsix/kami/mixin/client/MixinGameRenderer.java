package me.zeroeightsix.kami.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.CameraHurtEvent;
import me.zeroeightsix.kami.event.RenderEvent;
import me.zeroeightsix.kami.event.TargetEntityEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.function.Predicate;
@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    @Shadow
    @Final
    private Minecraft client;

    @Inject(method = "renderWorld",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/vertex/PoseStack;FJZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lcom/mojang/math/Matrix4f;)V",
                    shift = At.Shift.AFTER),
            cancellable = true,
            locals = LocalCapture.CAPTURE_FAILHARD)
    public void renderWorld(float tickDelta, long limitTime, PoseStack matrixStack1, CallbackInfo ci, boolean bl, Camera camera, PoseStack matrixStack2, Matrix4f matrix4f) {
        client.getProfiler().push("kamiWorldRender");

        RenderEvent.World worldRenderEvent = new RenderEvent.World(tickDelta, matrixStack1, matrix4f);
        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(matrixStack1.last().getModel());
        KamiMod.EVENT_BUS.post(worldRenderEvent);
        RenderSystem.popMatrix();
        if (worldRenderEvent.isCancelled()) {
            ci.cancel();
        }

        client.getProfiler().popPose();
    }

    @Inject(method = "bobViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void bobViewWhenHurt(PoseStack matrixStack, float f, CallbackInfo ci) {
        CameraHurtEvent event = new CameraHurtEvent(f);
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Redirect(method = "updateTargetedEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"))
    private EntityHitResult rayCast(Entity entity, Vec3 vec3d, Vec3 vec3d2, AABB box, Predicate<Entity> predicate, double d) {
        EntityHitResult result = ProjectileUtil.raycast(entity, vec3d, vec3d2, box, predicate, d);
        TargetEntityEvent event = new TargetEntityEvent(entity, vec3d, vec3d2, box, predicate, d, result);
        KamiMod.EVENT_BUS.post(event);
        return event.getTrace();
    }

}
