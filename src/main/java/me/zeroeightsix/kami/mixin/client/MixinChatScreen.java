package me.zeroeightsix.kami.mixin.client;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.zeroeightsix.kami.feature.command.Command;
import me.zeroeightsix.kami.feature.command.KamiCommandSource;
import me.zeroeightsix.kami.gui.windows.Settings;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen {

    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    public void sendMessage(String message, boolean addToRecent, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        String trimmed = message.trim();
        if (!trimmed.startsWith(String.valueOf(Settings.INSTANCE.getCommandPrefix()))) return;
        ci.cancel();

        if (addToRecent) mc.gui.hud.getChat().addRecentChat(trimmed);

        String command = trimmed.substring(1); // cut off command prefix
        try {
            Command.dispatcher.execute(command, new KamiCommandSource(mc.getConnection(), mc));
        } catch (CommandSyntaxException e) {
            if (mc.player != null) {
                mc.player.sendSystemMessage(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED));
            }
        }
    }

}
