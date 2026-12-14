package me.zeroeightsix.kami.mixin.client;

import me.zeroeightsix.kami.Colour;
import me.zeroeightsix.kami.feature.module.ItemHighlight;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinHandledScreen {
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void onDrawSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo info) {
        if (ItemHighlight.INSTANCE.getEnabled()) {
            Colour c = ItemHighlight.INSTANCE.getHighlightedItems().get(slot.getItem().getItem());
            if (c != null) {
                graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, c.asARGB());
            }
        }
    }
}
