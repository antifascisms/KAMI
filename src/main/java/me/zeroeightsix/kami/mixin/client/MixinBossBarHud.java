package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.RenderBossBarEvent;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

@Mixin(BossHealthOverlay.class)
public class MixinBossBarHud {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/util/Collection;iterator()Ljava/util/Iterator;"))
    public Iterator onRender(Collection collection, Operation<Iterator> original) {
        RenderBossBarEvent.GetIterator event = new RenderBossBarEvent.GetIterator((Iterator<LerpingBossEvent>) original.call(collection));
        KamiMod.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            return Collections.emptyIterator();
        }
        return event.getIterator();
    }

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/LerpingBossEvent;getName()Lnet/minecraft/network/chat/Component;"))
    public Component onAsFormattedString(LerpingBossEvent clientBossBar, Operation<Component> original) {
        RenderBossBarEvent.GetText event = new RenderBossBarEvent.GetText(clientBossBar, original.call(clientBossBar));
        KamiMod.EVENT_BUS.post(event);
        return event.getText();
    }

    @ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 10))
    public int modifySpacingConstant(int j) {
        RenderBossBarEvent.Spacing spacing = new RenderBossBarEvent.Spacing(j);
        KamiMod.EVENT_BUS.post(spacing);
        return spacing.getSpacing();
    }

}
