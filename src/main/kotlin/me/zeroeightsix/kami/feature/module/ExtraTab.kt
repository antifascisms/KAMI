package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zeroeightsix.kami.util.Friends.isFriend
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
@Module.Info(name = "ExtraTab", description = "Expands the player tab menu", category = Module.Category.RENDER)
object ExtraTab : Module() {
    @JvmField
    @Setting
    var tabSize = 80

    @Setting
    var highlightFriends = true

    @JvmStatic
    fun getPlayerName(networkPlayerInfoIn: PlayerInfo): Component? {
        val dname =
            if (networkPlayerInfoIn.displayName != null) networkPlayerInfoIn.displayName else PlayerTeam.formatNameForTeam(
                networkPlayerInfoIn.team,
                Component.literal(networkPlayerInfoIn.profile.name)
            )
        return if (highlightFriends && isFriend(dname!!.string)) dname.copy()
            .withStyle(ChatFormatting.GREEN) else dname
    }
}
