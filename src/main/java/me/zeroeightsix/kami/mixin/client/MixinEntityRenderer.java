package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.EntityOutlineEvent;
import me.zeroeightsix.kami.event.RenderPlayerNametagEvent;
import me.zeroeightsix.kami.feature.module.Nametags;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
    public void onShouldShowName(T entity, double distanceToCameraSq, CallbackInfoReturnable<Boolean> cir) {
        if (Nametags.INSTANCE.getEnabled() && Nametags.INSTANCE.getTargets().get(entity) != null) {
            cir.setReturnValue(false);
            return;
        }
        if (entity instanceof AbstractClientPlayer player) {
            RenderPlayerNametagEvent event = new RenderPlayerNametagEvent(player);
            KamiMod.EVENT_BUS.post(event);
            if (event.isCancelled()) cir.setReturnValue(false);
        }
    }

    /**
     * ESP and Chams colour entities by giving them a (coloured) glowing outline.
     */
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    public void onExtractRenderState(T entity, S state, float partialTicks, CallbackInfo ci) {
        EntityOutlineEvent event = new EntityOutlineEvent(entity, state.outlineColor);
        KamiMod.EVENT_BUS.post(event);
        if (!event.isCancelled()) state.outlineColor = event.getColour();
    }

}
