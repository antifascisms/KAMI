package me.zeroeightsix.kami.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.RenderGuiEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Gui.class)
public class MixinInGameHud {

    @Shadow
    @Final
    private Minecraft client;

    // This inject targets a point after vignette is rendered, but before any other GUI element.
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getArmorStack(I)Lnet/minecraft/world/item/ItemStack;"))
    public void onGetArmorStack(PoseStack matrices, float tickDelta, CallbackInfo ci) {
        RenderGuiEvent event = new RenderGuiEvent(Minecraft.getInstance().getWindow(), matrices);
        client.getProfiler().push("kamiGuiRender");
        KamiMod.EVENT_BUS.post(event);
        client.getProfiler().popPose();
        if (event.isCancelled()) {
            ci.cancel();
        } else {
            // Listeners for RenderGuiEvent draw text.https://i.redd.it/ofdlip89ixh51.jpg
            // It looks like drawing text disables blend sometimes,
            // making the hotbar (first thing rendered after this), look opaque.
            // We make sure it's enabled back here.
            RenderSystem.enableBlend();
        }
    }

}
