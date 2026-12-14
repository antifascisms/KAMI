package me.zeroeightsix.kami.feature.command

import me.zeroeightsix.kami.mc
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.multiplayer.ClientSuggestionProvider
import net.minecraft.network.chat.Component
import net.minecraft.server.permissions.PermissionSet

class KamiCommandSource(client: ClientPacketListener, minecraftClient: Minecraft) :
    ClientSuggestionProvider(client, minecraftClient, PermissionSet.ALL_PERMISSIONS) {
    fun sendFeedback(text: Component) {
        mc.player?.sendSystemMessage(text)
    }
}
