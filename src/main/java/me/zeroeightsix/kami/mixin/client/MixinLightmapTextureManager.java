package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.feature.module.Brightness;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(LightTexture.class)
public class MixinLightmapTextureManager {

    private boolean nightVision;

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionStrength(Lnet/minecraft/world/entity/LivingEntity;F)F"))
    public float getNightVisionStrength(LivingEntity entity, float tickDelta) {
        return nightVision ? Brightness.getCurrentBrightness() : GameRenderer.getNightVisionStrength(entity, tickDelta);
    }

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasStatusEffect(Lnet/minecraft/world/effect/MobEffect;)Z", ordinal = 0))
    public boolean hasStatusEffect(LocalPlayer entity, MobEffect statusEffect) {
        return (nightVision = Brightness.shouldBeActive()) || entity.hasStatusEffect(statusEffect);
    }
}
