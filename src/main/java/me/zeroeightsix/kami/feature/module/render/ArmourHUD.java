package me.zeroeightsix.kami.feature.module.render;

import com.mojang.blaze3d.platform.GlStateManager;
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.RenderGuiEvent;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.util.Wrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
@Module.Info(name = "ArmourHUD", category = Module.Category.RENDER)
public class ArmourHUD extends Module {

    private static ItemRenderer itemRender = Minecraft.getInstance().getItemRenderer();

    @Setting(name = "Damage")
    private boolean damage = false;

    @EventHandler
    public Listener<RenderGuiEvent> renderListener = new Listener<>(event -> {
        ItemRenderer itemRenderer = Wrapper.getMinecraft().getItemRenderer();

        GlStateManager.enableTexture();

        int i = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2;
        int iteration = 0;
        int y = Minecraft.getInstance().getWindow().getGuiScaledHeight() - 55 - (mc.player.isUnderWater() ? 10 : 0);
        for (ItemStack is : mc.player.inventory.armor) {
            iteration++;
            if (is.isEmpty()) continue;
            int x = i - 90 + (9 - iteration) * 20 + 2;
            GlStateManager.enableDepthTest();

            itemRenderer.blitOffset = 200F;
            itemRenderer.renderAndDecorateItem(is, x, y);
            itemRenderer.renderGuiItemOverlay(mc.font, is, x, y);
            itemRenderer.blitOffset = 0F;

            GlStateManager.enableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();

            String s = is.getCount() > 1 ? is.getCount() + "" : "";
            mc.font.drawShadow(event.getMatrixStack(), s, x + 19 - 2 - mc.font.getWidth(s), y + 9, 0xffffff);

            if (damage) {
                int green = (int) ((((float) is.getMaxDamage() - (float) is.getDamageValue()) / (float) is.getMaxDamage()) * 255);
                int red = 255 - green;
                int dmg = 100 - (int) (red / 255f * 100);
                int colour = (0xFF << 24) | (red << 16) | (green << 8);
                mc.font.drawShadow(event.getMatrixStack(), dmg + "", x + 8 - mc.font.getWidth(dmg + "") / 2, y - 11, colour);
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.disableLighting();
    });

}
