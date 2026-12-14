package me.zeroeightsix.kami.feature.command

import me.zeroeightsix.kami.mc
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientSuggestionProvider
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.network.chat.Component
class KamiCommandSource(client: ClientPacketListener?, minecraftClient: Minecraft?) :
    ClientSuggestionProvider(client, minecraftClient) {
    fun sendFeedback(text: Component?) {
        mc.player?.sendMessage(text, false)
    }
}
