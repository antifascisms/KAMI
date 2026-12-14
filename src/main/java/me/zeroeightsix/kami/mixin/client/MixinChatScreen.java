package me.zeroeightsix.kami.mixin.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import me.zeroeightsix.kami.feature.command.Command;
import me.zeroeightsix.kami.feature.command.KamiCommandSource;
import me.zeroeightsix.kami.gui.windows.Settings;
import me.zeroeightsix.kami.util.Wrapper;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.ChatFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
@Mixin(ChatScreen.class)
public abstract class MixinChatScreen {

    @Redirect(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/ChatScreen;sendMessage(Ljava/lang/String;)V"))
    public void sendMessage(ChatScreen screen, String message) {
        if (message.startsWith(String.valueOf(Settings.INSTANCE.getCommandPrefix()))) {
            Wrapper.getMinecraft().gui.getChatHud().addToMessageHistory(message);

            message = message.substring(1); // cut off command prefix

            try {
                Command.dispatcher.execute(message, new KamiCommandSource(Wrapper.getMinecraft().getConnection(), Wrapper.getMinecraft()));
            } catch (CommandSyntaxException e) {
                Wrapper.getPlayer().sendSystemMessage(Component.literal(e.getMessage()).setStyle(Style.EMPTY.withColor(ChatFormatting.RED)), UUID.randomUUID());
            }
        } else {
            screen.sendMessage(message);
        }
    }

}
