package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import me.zeroeightsix.kami.mc
import net.minecraft.commands.SharedSuggestionProvider
object VClipCommand : Command() {
    override fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>) {
        dispatcher register rootLiteral("vclip") {
            float("height") {
                does { ctx ->
                    mc.player?.let {
                        it.setPos(
                            it.x,
                            it.y + ("height".from<Float, SharedSuggestionProvider>(ctx)),
                            it.z
                        )
                    }
                    0
                }
            }
        }
    }
}
