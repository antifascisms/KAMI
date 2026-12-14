package me.zeroeightsix.kami.feature.module.render;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.RenderGuiEvent;
import me.zeroeightsix.kami.feature.module.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

@Module.Info(name = "ArmourHUD", category = Module.Category.RENDER)
public class ArmourHUD extends Module {

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    @Setting(name = "Damage")
    private boolean damage = false;

    @EventHandler
    public Listener<RenderGuiEvent> renderListener = new Listener<>(event -> {
        if (mc.player == null) return;
        GuiGraphicsExtractor graphics = event.getGraphics();

        int i = event.getWindow().getGuiScaledWidth() / 2;
        int y = event.getWindow().getGuiScaledHeight() - 55 - (mc.player.isUnderWater() ? 10 : 0);
        int iteration = 0;
        for (EquipmentSlot slot : SLOTS) {
            iteration++;
            ItemStack is = mc.player.getItemBySlot(slot);
            if (is.isEmpty()) continue;
            int x = i - 90 + (9 - iteration) * 20 + 2;

            graphics.item(is, x, y);
            graphics.itemDecorations(mc.font, is, x, y);

            if (damage && is.isDamageableItem()) {
                int green = (int) ((((float) is.getMaxDamage() - (float) is.getDamageValue()) / (float) is.getMaxDamage()) * 255);
                int red = 255 - green;
                int dmg = 100 - (int) (red / 255f * 100);
                int colour = (0xFF << 24) | (red << 16) | (green << 8);
                String text = Integer.toString(dmg);
                graphics.text(mc.font, text, x + 8 - mc.font.width(text) / 2, y - 11, colour, true);
            }
        }
    });

}
