package me.zeroeightsix.kami.mixin.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import me.zeroeightsix.kami.feature.command.Command;
import me.zeroeightsix.kami.gui.windows.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

@Mixin(CommandSuggestions.class)
public abstract class MixinCommandSuggestor {

    @Shadow @Final private EditBox input;
    @Shadow @Final private boolean commandsOnly;
    @Shadow private @Nullable ParseResults<ClientSuggestionProvider> currentParse;
    @Shadow private @Nullable CompletableFuture<Suggestions> pendingSuggestions;
    @Shadow private boolean keepSuggestions;

    @Shadow
    protected abstract void updateUsageInfo(ParseResults<ClientSuggestionProvider> currentParse, Suggestions suggestions);

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "updateCommandInfo", at = @At("HEAD"), cancellable = true)
    public void refresh(CallbackInfo ci) {
        if (commandsOnly) return; // Command block
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        String command = this.input.getValue();
        StringReader reader = new StringReader(command);
        if (!(reader.canRead() && reader.peek() == Settings.INSTANCE.getCommandPrefix())) return;
        reader.skip();

        ci.cancel();
        if (this.currentParse != null && !this.currentParse.getReader().getString().equals(command)) {
            this.currentParse = null;
        }
        if (!this.keepSuggestions) {
            this.input.setSuggestion(null);
        }

        CommandDispatcher<SharedSuggestionProvider> dispatcher = Command.dispatcher;
        if (this.currentParse == null) {
            this.currentParse = (ParseResults) dispatcher.parse(reader, mc.player.connection.getSuggestionsProvider());
        }

        int cursor = this.input.getCursorPosition();
        if (cursor >= 1 && !this.keepSuggestions) {
            ParseResults parse = this.currentParse;
            CompletableFuture<Suggestions> future = dispatcher.getCompletionSuggestions(parse, cursor);
            this.pendingSuggestions = future;
            future.thenAccept(suggestions -> {
                if (this.pendingSuggestions == future && future.isDone()) {
                    this.updateUsageInfo(parse, suggestions);
                }
            });
        }
    }

}
